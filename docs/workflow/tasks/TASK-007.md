# Task

## Basic Information

### Task ID

TASK-007

### Title

Migrate `core:update`

### Type

refactor

### Priority

P1

### Status

DONE

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, test của `core:update` vào `app`, giữ nguyên hành vi `UpdateChecker`
seam + `NoOpUpdateChecker` + `@BindsOptionalOf`.

---

# Background

`core:update` chỉ còn `app` phụ thuộc sau khi `feature:settings` (dùng `core:update`) đã migrate
ở TASK-004. Module nhỏ (chỉ 2 file main + 1 test), rủi ro thấp, tách riêng vì không liên quan
trực tiếp tới `core:datastore`/`core:ui` (TASK-006).

---

# Scope

- Di chuyển source: `core/update/src/main/java/com/wz/base/update/**` →
  `app/src/main/java/com/wz/base/update/**`; test → `app/src/test/java/...`.
- `core:update` manifest rỗng — không cần merge.
- `app/build.gradle.kts`: xoá `implementation(project(":core:update"))`.

---

# Out of Scope

- Không đổi `UpdateStatus` (Required/Available/UpToDate) logic.
- Không xoá module `core/update` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-004 (DONE).

---

# Acceptance Criteria

- Build/test PASS.
- Settings → "Check for updates" vẫn hiển thị đúng dialog (mặc định NoOp → "up to date").
- Không còn `project(":core:update")` trong `app/build.gradle.kts`; module cũ vẫn còn trên đĩa.

---

# Implementation Notes

Module không có resource XML — rủi ro R-class/ViewBinding (TASK-001 mục 4) không áp dụng.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-007-migrate-update

---

# Pull Request

pull-requests/PR-007/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

---

# Deliverables

- Source + test `core:update` trong `app`.

---

# Risks

Rủi ro thấp — module nhỏ, đã hết dependent ngoài `app`, không có resource.

---

# Rollback consideration

Revert PR-007; khôi phục `project(":core:update")`; module cũ vẫn nguyên trên đĩa.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

## Start Time

2026-08-05 16:00:00 (UTC+7)

## Completion Time

2026-08-05 16:30:00 (UTC+7)

## Branch

refactor/task-007-migrate-update

## Commit

aa4c538 — refactor: migrate core update into app (TASK-007)

## Build Result

PASS — `./gradlew clean assembleDebug` (BUILD SUCCESSFUL, 15s)

## Test Result

PASS — `./gradlew :app:testDebugUnitTest` (53 tests: 1 NoOpUpdateChecker mới, cộng 52 test trước
đó); `./gradlew check` PASS; `./gradlew testDebugUnitTest ktlintCheck detekt` PASS.

## Files Changed

Source di chuyển (2 file, `git mv`):

- `app/src/main/java/com/wz/base/update/UpdateChecker.kt`
- `app/src/main/java/com/wz/base/update/di/UpdateOptionalModule.kt`

Test di chuyển (1 file, `git mv`):

- `app/src/test/java/com/wz/base/update/NoOpUpdateCheckerTest.kt`

Gradle:

- `app/build.gradle.kts`: xoá `implementation(project(":core:update"))`. Không cần thêm dependency
  mới (coroutines-core đã có sẵn qua `kotlinx-coroutines-android`).

Docs:

- `docs/workflow/tasks/TASK-007.md` — Status → IN_REVIEW, Implementation Report, History.
- `docs/workflow/pull-requests/PR-007/PR-007.md` — tạo mới.

## Implementation Notes

- Module không có resource XML/manifest → rủi ro R-class/ViewBinding không áp dụng; không cần sửa
  import nào.
- `com.wz.base.update.*` được `feature:settings` (trong `app` từ TASK-004) dùng qua
  `SettingsViewModel`/`SettingsActivity` — sau khi cả 2 cùng nằm trong `app`, reference vẫn resolve
  (build xanh xác nhận).
- `core:update` từng khai `api(kotlinx-coroutines-core)`; `app` có `kotlinx-coroutines-android`
  (kéo theo core transitively) nên không cần thêm dependency trùng.
- Module `core/update` cũ còn trên đĩa (chỉ còn `build.gradle.kts`), `settings.gradle.kts` không
  đổi.
- Smoke test "Settings → Check for updates → 'up to date'" không chạy được trong CLI — cần xác nhận
  trên device/emulator (đây là hành vi NoOp mặc định, rủi ro thấp).

---

# Review Result

APPROVED — xem `docs/workflow/pull-requests/PR-007/review-001.md` (Review #1, 2026-08-05 13:05).
Build/`check`/`:app:testDebugUnitTest` verify độc lập bởi Planning Agent: PASS (53 test, đếm lại
khớp báo cáo). Không có Review Item nào — PR tối giản, đúng toàn bộ Scope/Out of Scope.

---

# Merge Result

MERGED — merge commit `e19a537` vào `master`, 2026-08-05 13:10 (UTC+7). Chi tiết:
`docs/workflow/pull-requests/PR-007/merge-report.md`.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-004 MERGED/DONE; TASK-006 cũng đã DONE nhưng
TASK-007 không phụ thuộc trực tiếp TASK-006)

READY → IN_PROGRESS (2026-08-05, Implementation Agent)

IN_PROGRESS → IN_REVIEW (2026-08-05, Implementation Agent)

IN_REVIEW → APPROVED (2026-08-05, Planning Agent — Review #1 APPROVED)

APPROVED → MERGED → DONE (2026-08-05, Planning Agent — merge commit `e19a537`)
