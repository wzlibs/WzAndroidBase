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

READY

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

---

# Review Result

Chỉ được cập nhật bởi Planning Agent.

---

# Merge Result

Chỉ được cập nhật sau khi Merge.

---

# History

TODO (2026-08-05, Planning Agent)

TODO → READY (2026-08-05, Planning Agent — TASK-004 MERGED/DONE; TASK-006 cũng đã DONE nhưng
TASK-007 không phụ thuộc trực tiếp TASK-006)
