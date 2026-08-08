from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .core import Dispatcher, OpenCodeRunner, Workflow, WorkflowError


def _root(value: str | None) -> Path:
    return Path(value or ".").resolve()


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description="Chạy workflow phát triển AI từ đầu tới cuối.")
    parser.add_argument("--project-root", default=".")
    parser.add_argument("--opencode", default="opencode", help="Đường dẫn executable OpenCode")
    parser.add_argument("--agent", help="Tên OpenCode agent (tuỳ chọn)")
    parser.add_argument("--auto", action="store_true", help="Tự động approve permission của OpenCode")
    parser.add_argument("--max-review-rounds", type=int, default=3)
    parser.add_argument("--recover-in-progress", action="store_true")

    subparsers = parser.add_subparsers(dest="command", required=True)
    run = subparsers.add_parser("run", help="Bắt đầu và chạy feature tới khi hoàn tất")
    run.add_argument("request", nargs="?", help="Yêu cầu feature; sẽ hỏi nếu bỏ trống")

    resume = subparsers.add_parser("resume", help="Tiếp tục feature hiện tại hoặc feature được chỉ định")
    resume.add_argument("feature", nargs="?")

    status = subparsers.add_parser("status", help="Hiển thị trạng thái các task")
    status.add_argument("feature", nargs="?")

    dry_run = subparsers.add_parser("dry-run", help="Hiển thị role tiếp theo mà không gọi OpenCode")
    dry_run.add_argument("feature")
    return parser


def _dispatcher(args: argparse.Namespace, root: Path) -> Dispatcher:
    runner = OpenCodeRunner(args.opencode, agent=args.agent, auto_approve=args.auto)
    return Dispatcher(
        root,
        runner,
        max_review_rounds=args.max_review_rounds,
        recover_in_progress=args.recover_in_progress,
    )


def _feature_from_pointer(root: Path) -> str:
    pointer = root / ".agents" / "workflow" / "current-feature"
    return pointer.read_text(encoding="utf-8").strip()


def main(argv: list[str] | None = None) -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
    if hasattr(sys.stderr, "reconfigure"):
        sys.stderr.reconfigure(encoding="utf-8")
    args = build_parser().parse_args(argv)
    root = _root(args.project_root)
    try:
        if args.max_review_rounds < 1:
            raise WorkflowError("--max-review-rounds must be at least 1")
        dispatcher = _dispatcher(args, root)
        if args.command == "run":
            request = args.request or input("Yêu cầu feature: ").strip()
            if not request:
                raise WorkflowError("Yêu cầu feature không được để trống")
            print(dispatcher.run_feature(request))
        elif args.command == "resume":
            print(dispatcher.resume(args.feature))
        elif args.command == "dry-run":
            actions = dispatcher.dry_run(args.feature)
            print("\n".join(actions) if actions else "Không có gì cần chạy")
        elif args.command == "status":
            feature = args.feature or _feature_from_pointer(root)
            tasks = Workflow(root, feature).tasks()
            print(f"Feature: {feature}")
            for task in tasks:
                dependencies = ", ".join(task.depends_on) or "-"
                print(f"{task.id}: {task.status} | depends_on: {dependencies} | {task.title}")
        return 0
    except (OSError, WorkflowError) as error:
        print(f"workflow: {error}")
        return 1
