from __future__ import annotations

import re
import subprocess
from contextlib import contextmanager
from dataclasses import dataclass
from os import O_CREAT, O_EXCL, O_WRONLY, close, getpid, open as open_file
from pathlib import Path
from typing import Iterator, Protocol


VALID_STATUSES = {
    "pending",
    "in_progress",
    "in_review",
    "changes_requested",
    "done",
}


class WorkflowError(RuntimeError):
    """Raised when workflow artifacts cannot be safely dispatched."""


@dataclass(frozen=True)
class AgentResult:
    returncode: int
    output: str = ""


class AgentRunner(Protocol):
    """Adapter interface for invoking a workflow role."""

    def run(self, role: str, prompt: str, project_root: Path) -> AgentResult:
        ...


class OpenCodeRunner:
    """Invoke OpenCode in non-interactive run mode."""

    def __init__(
        self,
        executable: str = "opencode",
        *,
        agent: str | None = None,
        auto_approve: bool = False,
    ) -> None:
        self.executable = executable
        self.agent = agent
        self.auto_approve = auto_approve

    def run(self, role: str, prompt: str, project_root: Path) -> AgentResult:
        command = [
            self.executable,
            "run",
            "--dir",
            str(project_root),
            "--format",
            "json",
        ]
        if self.agent:
            command.extend(["--agent", self.agent])
        if self.auto_approve:
            command.append("--auto")
        command.append(prompt)

        completed = subprocess.run(
            command,
            cwd=project_root,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            check=False,
        )
        return AgentResult(completed.returncode, completed.stdout)


@dataclass(frozen=True)
class Task:
    id: str
    title: str
    status: str
    depends_on: tuple[str, ...]
    path: Path


@dataclass(frozen=True)
class PlanTask:
    id: str
    title: str
    depends_on: tuple[str, ...]


def _parse_scalar(value: str) -> str:
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] and value[0] in {'"', "'"}:
        return value[1:-1]
    return value


def _parse_list(value: str) -> tuple[str, ...]:
    value = value.strip()
    if value == "[]":
        return ()
    if not (value.startswith("[") and value.endswith("]")):
        raise WorkflowError(f"depends_on must be a YAML list, got: {value}")
    return tuple(
        _parse_scalar(item)
        for item in value[1:-1].split(",")
        if item.strip()
    )


def _frontmatter(path: Path) -> dict[str, str]:
    text = path.read_text(encoding="utf-8")
    lines = text.splitlines()
    if not lines or lines[0].strip() != "---":
        raise WorkflowError(f"Task has no YAML frontmatter: {path}")
    try:
        end = next(index for index, line in enumerate(lines[1:], 1) if line.strip() == "---")
    except StopIteration as error:
        raise WorkflowError(f"Unclosed YAML frontmatter: {path}") from error

    values: dict[str, str] = {}
    for line in lines[1:end]:
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if ":" not in line:
            raise WorkflowError(f"Invalid frontmatter line in {path}: {line}")
        key, value = line.split(":", 1)
        values[key.strip()] = value.strip()
    return values


def load_task(path: Path) -> Task:
    values = _frontmatter(path)
    required = {"id", "title", "status", "depends_on", "sdd_ref"}
    missing = required - values.keys()
    if missing:
        raise WorkflowError(f"Task {path} is missing fields: {', '.join(sorted(missing))}")
    task_id = _parse_scalar(values["id"])
    title = _parse_scalar(values["title"])
    status = _parse_scalar(values["status"])
    if status not in VALID_STATUSES:
        raise WorkflowError(f"Task {path} has invalid status: {status}")
    return Task(task_id, title, status, _parse_list(values["depends_on"]), path)


def load_plan(path: Path) -> list[PlanTask]:
    rows: list[PlanTask] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        if not line.strip().startswith("|"):
            continue
        cells = [cell.strip() for cell in line.strip().strip("|").split("|")]
        if len(cells) != 3 or cells[0].lower() in {"id", "---"}:
            continue
        task_id, title, dependency = cells
        if not re.fullmatch(r"-+", task_id):
            dependencies = () if dependency in {"", "—", "-"} else tuple(
                item.strip() for item in dependency.split(",") if item.strip()
            )
            rows.append(PlanTask(task_id, title, dependencies))
    if not rows:
        raise WorkflowError(f"No task rows found in plan: {path}")
    return rows


class Workflow:
    def __init__(self, project_root: Path, feature: str) -> None:
        if not re.fullmatch(r"[A-Za-z0-9][A-Za-z0-9._-]*", feature):
            raise WorkflowError(f"Invalid feature slug: {feature!r}")
        self.project_root = project_root
        self.feature = feature
        self.workflow_root = project_root / ".agents" / "workflow" / feature
        self.plan_path = self.workflow_root / "plan.md"
        self.tasks_root = self.workflow_root / "tasks"

    @property
    def sdd_path(self) -> Path:
        return self.project_root / "docs" / "sdd" / f"{self.feature}.md"

    def validate(self) -> None:
        if not self.plan_path.is_file():
            raise WorkflowError(f"Plan not found: {self.plan_path}")
        if not self.tasks_root.is_dir():
            raise WorkflowError(f"Task directory not found: {self.tasks_root}")

    def tasks(self) -> list[Task]:
        self.validate()
        files = sorted(self.tasks_root.glob("*.md"))
        loaded = [load_task(path) for path in files]
        by_id = {task.id: task for task in loaded}
        if len(by_id) != len(loaded):
            raise WorkflowError(f"Duplicate task id in {self.tasks_root}")
        for task in loaded:
            missing = set(task.depends_on) - set(by_id)
            if missing:
                raise WorkflowError(
                    f"Task {task.id} depends on missing task(s): {', '.join(sorted(missing))}"
                )

        ordered: list[Task] = []
        for planned in load_plan(self.plan_path):
            task = by_id.get(planned.id)
            if task is None:
                raise WorkflowError(f"Plan task {planned.id} has no task file")
            ordered.append(task)
        extra = set(by_id) - {task.id for task in ordered}
        if extra:
            raise WorkflowError(f"Task files missing from plan: {', '.join(sorted(extra))}")
        return ordered

    def ready_task(self) -> Task | None:
        tasks = self.tasks()
        by_id = {task.id: task for task in tasks}
        for task in tasks:
            if task.status not in {"pending", "changes_requested"}:
                continue
            if all(by_id.get(dependency) and by_id[dependency].status == "done" for dependency in task.depends_on):
                return task
        return None

    def task_in_review(self) -> Task | None:
        matches = [task for task in self.tasks() if task.status == "in_review"]
        if len(matches) > 1:
            raise WorkflowError("More than one task is in_review")
        return matches[0] if matches else None

    def interrupted_task(self) -> Task | None:
        matches = [task for task in self.tasks() if task.status == "in_progress"]
        if len(matches) > 1:
            raise WorkflowError("More than one task is in_progress")
        return matches[0] if matches else None

    def is_done(self) -> bool:
        return all(task.status == "done" for task in self.tasks())


def _prompt(role: str, workflow: Workflow, task: Task | None, request: str | None = None) -> str:
    lines = [
        f"Bạn đang thực hiện vai trò {role} cho feature '{workflow.feature}'.",
        f"Đọc và tuân thủ .agents/skills/{role}/SKILL.md trước khi thực hiện.",
        "Làm việc trực tiếp trên project hiện tại và tuân thủ docs/workflow.md.",
    ]
    if request:
        lines.append(f"Yêu cầu feature của người dùng:\n{request}")
    if task:
        lines.extend(
            [
                f"Task cần xử lý: {task.path}",
                f"Task id: {task.id}; status hiện tại: {task.status}.",
                "Không chuyển sang task khác.",
            ]
        )
    if role == "developer":
        lines.append("Nếu đây là recovery từ in_progress, hãy kiểm tra phần việc hiện có trước khi tiếp tục; không được xoá hoặc loại bỏ thay đổi hiện tại.")
    if role == "reviewer":
        lines.append("Nếu approve, bắt buộc đặt status: done trước khi stage và tạo một git commit mới chứa task file cùng các thay đổi thuộc task, kể cả khi đây là task cuối. Nếu yêu cầu sửa, không commit.")
    return "\n\n".join(lines)


class Dispatcher:
    def __init__(
        self,
        project_root: Path,
        runner: AgentRunner,
        *,
        max_review_rounds: int = 3,
        recover_in_progress: bool = False,
    ) -> None:
        self.project_root = project_root
        self.runner = runner
        self.max_review_rounds = max_review_rounds
        self.recover_in_progress = recover_in_progress

    def run_feature(self, request: str) -> str:
        with self._lock():
            result = self.runner.run("analyst", _prompt("analyst", self._placeholder(), request=request), self.project_root)
            self._require_success("analyst", result)
            feature = self._current_feature()
            self._ensure_plan(feature)
            return self._run_tasks(feature)

    def resume(self, feature: str | None = None) -> str:
        with self._lock():
            feature = feature or self._current_feature()
            self._ensure_plan(feature)
            return self._run_tasks(feature)

    def dry_run(self, feature: str) -> list[str]:
        workflow = Workflow(self.project_root, feature)
        if workflow.is_done():
            return []
        interrupted = workflow.interrupted_task()
        if interrupted:
            if not self.recover_in_progress:
                raise WorkflowError(f"Task {interrupted.id} is in_progress; use --recover-in-progress")
            return [f"developer {interrupted.id}"]
        review = workflow.task_in_review()
        if review:
            return [f"reviewer {review.id}"]
        task = workflow.ready_task()
        if task:
            return [f"developer {task.id}", f"reviewer {task.id}"]
        raise WorkflowError("No runnable task found")

    def _run_tasks(self, feature: str) -> str:
        workflow = Workflow(self.project_root, feature)
        review_rounds: dict[str, int] = {}
        while not workflow.is_done():
            existing_review = workflow.task_in_review()
            if existing_review:
                self._run_review(workflow, existing_review, review_rounds)
                workflow = Workflow(self.project_root, feature)
                continue

            interrupted = workflow.interrupted_task()
            if interrupted:
                if not self.recover_in_progress:
                    raise WorkflowError(
                        f"Task {interrupted.id} is in_progress; rerun with --recover-in-progress after checking its worktree"
                    )
                task = interrupted
            else:
                task = workflow.ready_task()

            if task:
                result = self.runner.run("developer", _prompt("developer", workflow, task), self.project_root)
                self._require_success("developer", result)
                workflow = Workflow(self.project_root, feature)

            review = workflow.task_in_review()
            if review is None:
                if workflow.is_done():
                    break
                if task is not None:
                    raise WorkflowError(f"Developer did not move task {task.id} to in_review")
                raise WorkflowError("No runnable task found")

            self._run_review(workflow, review, review_rounds)
            workflow = Workflow(self.project_root, feature)

        return f"Feature '{feature}' completed"

    def _run_review(
        self,
        workflow: Workflow,
        review: Task,
        review_rounds: dict[str, int],
    ) -> None:
        before_head = self._git_head()
        result = self.runner.run("reviewer", _prompt("reviewer", workflow, review), self.project_root)
        self._require_success("reviewer", result)
        updated = Workflow(self.project_root, workflow.feature)
        if updated.task_in_review() is not None:
            raise WorkflowError(f"Reviewer did not finish task {review.id}")
        review_rounds[review.id] = review_rounds.get(review.id, 0) + 1
        reviewed_task = next(task for task in updated.tasks() if task.id == review.id)
        after_head = self._git_head()
        if reviewed_task.status == "done":
            if after_head == before_head:
                raise WorkflowError(
                    f"Reviewer marked task {review.id} done without creating a commit"
                )
            task_path = reviewed_task.path.relative_to(self.project_root).as_posix()
            committed_files = self._git_commit_files(after_head)
            if task_path not in committed_files:
                raise WorkflowError(
                    f"Approve commit for task {review.id} does not contain {task_path}"
                )
            committed_task = self._git_show(after_head, task_path)
            if not re.search(r"^status:\s*done\s*$", committed_task, re.MULTILINE):
                raise WorkflowError(
                    f"Approve commit for task {review.id} does not contain status: done"
                )
        elif reviewed_task.status == "changes_requested":
            if after_head != before_head:
                raise WorkflowError(
                    f"Reviewer committed changes while requesting fixes for task {review.id}"
                )
        else:
            raise WorkflowError(
                f"Reviewer left task {review.id} in unexpected status: {reviewed_task.status}"
            )
        if (
            reviewed_task.status == "changes_requested"
            and review_rounds[review.id] >= self.max_review_rounds
        ):
            raise WorkflowError("Maximum review rounds exceeded")

    def _ensure_plan(self, feature: str) -> None:
        workflow = Workflow(self.project_root, feature)
        if workflow.plan_path.is_file():
            return
        if not workflow.sdd_path.is_file():
            raise WorkflowError(f"SDD not found for feature '{feature}': {workflow.sdd_path}")
        result = self.runner.run("architect", _prompt("architect", workflow), self.project_root)
        self._require_success("architect", result)
        workflow.validate()

    def _current_feature(self) -> str:
        pointer = self.project_root / ".agents" / "workflow" / "current-feature"
        if not pointer.is_file():
            raise WorkflowError(f"Feature pointer not found: {pointer}")
        feature = pointer.read_text(encoding="utf-8").strip()
        if not feature or "/" in feature or "\\" in feature or feature in {".", ".."}:
            raise WorkflowError(f"Invalid feature pointer: {feature!r}")
        return feature

    def _placeholder(self) -> Workflow:
        return Workflow(self.project_root, "pending-feature")

    def _git_head(self) -> str:
        return self._git_output(["rev-parse", "HEAD"])

    def _git_commit_files(self, revision: str) -> set[str]:
        output = self._git_output(
            ["diff-tree", "--no-commit-id", "--name-only", "-r", revision]
        )
        return {line.strip() for line in output.splitlines() if line.strip()}

    def _git_show(self, revision: str, path: str) -> str:
        return self._git_output(["show", f"{revision}:{path}"])

    def _git_output(self, arguments: list[str]) -> str:
        completed = subprocess.run(
            ["git", *arguments],
            cwd=self.project_root,
            text=True,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            check=False,
        )
        if completed.returncode != 0:
            raise WorkflowError(f"git {' '.join(arguments)} failed:\n{completed.stdout}")
        return completed.stdout.strip()

    @contextmanager
    def _lock(self) -> Iterator[None]:
        lock_path = self.project_root / ".agents" / "workflow" / ".dispatcher.lock"
        lock_path.parent.mkdir(parents=True, exist_ok=True)
        try:
            descriptor = open_file(lock_path, O_CREAT | O_EXCL | O_WRONLY)
        except FileExistsError as error:
            raise WorkflowError(f"Another Dispatcher is running: {lock_path}") from error
        try:
            with open(lock_path, "w", encoding="utf-8") as lock:
                lock.write(f"pid={getpid()}\n")
            close(descriptor)
            yield
        finally:
            lock_path.unlink(missing_ok=True)

    @staticmethod
    def _require_success(role: str, result: AgentResult) -> None:
        if result.returncode != 0:
            raise WorkflowError(f"{role} failed with exit code {result.returncode}\n{result.output}")
