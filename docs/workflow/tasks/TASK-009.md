# Task

## Basic Information

### Task ID

TASK-009

### Title

Migrate `core:remote-config` + `core:designsystem`

### Type

refactor

### Priority

P1

### Sprint

SPRINT-004

### Status

TODO

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source/test của `core:remote-config` và toàn bộ resource của
`core:designsystem` vào `app`, giữ nguyên hành vi `RemoteConfig` seam và toàn bộ theme/màu/kích
thước dùng chung.

---

# Background

Theo wave-plan TASK-001: `core:remote-config` chỉ còn `app` phụ thuộc sau khi `core:ads` (dùng
`core:remote-config`) đã migrate ở TASK-008. `core:designsystem` chỉ còn `app` phụ thuộc sau khi
`core:ui` (dùng `core:designsystem`) đã migrate ở TASK-006. Gộp 2 module vào 1 Task vì cả 2 đều
là "wave 3" (điều kiện đã thoả sau TASK-006 + TASK-008), không phụ thuộc lẫn nhau.

---

# Scope

- Di chuyển source: `core/remote-config/src/main/java/com/wz/base/remoteconfig/**` →
  `app/src/main/java/com/wz/base/remoteconfig/**`; test → `app/src/test/java/...`.
- Di chuyển resource `core:designsystem` (không có code Kotlin, chỉ resource) vào
  `app/src/main/res/`:
  - `values/colors.xml` → merge vào `app/src/main/res/values/colors.xml` (file mới, `app` hiện
    chưa có `colors.xml` riêng — copy nguyên vẹn).
  - `values-night/colors.xml` → tạo `app/src/main/res/values-night/colors.xml` (mới).
  - `values/dimens.xml` → tạo mới trong `app`.
  - `values/themes.xml` (định nghĩa `Theme.WzBase`) → tạo mới trong `app`.
  - `values/strings.xml` (4 key `wz_loading`/`wz_empty`/`wz_error`/`wz_retry`) → merge vào
    `app/src/main/res/values/strings.xml` (không trùng theo rà soát TASK-001).
  - `layout/view_loading.xml`, `view_empty.xml`, `view_error.xml` → copy vào
    `app/src/main/res/layout/`.
- `app/src/main/AndroidManifest.xml`: xác nhận `android:theme="@style/Theme.WzBase"` (đã có sẵn
  ở `<application>`) vẫn resolve đúng sau khi `themes.xml` chuyển vào `app` (theme name không
  đổi).
- `app/build.gradle.kts`: xoá `implementation(project(":core:remote-config"))`,
  `implementation(project(":core:designsystem"))`.

---

# Out of Scope

- Không migrate `core:common` (TASK-010, module cuối cùng).
- Không đổi màu sắc, dimens, theme attribute nào.
- Không xoá module `core/remote-config`, `core/designsystem` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-006 (DONE), TASK-008 (DONE).

---

# Acceptance Criteria

- Build/test PASS.
- Toàn bộ UI (theme sáng/tối, view_loading/view_empty/view_error nếu đang dùng ở đâu đó, màu sắc
  Material3) hiển thị y hệt trước khi migrate — smoke test toàn bộ màn hình.
- `RemoteConfig.refresh()` vẫn được gọi đúng lúc `WzBaseApplication.onCreate()`.
- Không còn `project(":core:remote-config")`/`project(":core:designsystem")` trong
  `app/build.gradle.kts`; 2 module cũ vẫn còn trên đĩa.

---

# Implementation Notes

- `core:designsystem` là module resource-only, không có package Kotlin — theo ADR-001, resource
  của nó merge thẳng vào `app/src/main/res/`, không tạo package `designsystem/` trong
  `app/src/main/java/`.
- Đây là lần đầu tiên `app` có `colors.xml`/`dimens.xml`/`themes.xml` riêng — xác nhận không có
  resource nào khác trong `app` (từ các Task trước) vô tình định nghĩa lại cùng tên.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source `core:remote-config`.
- [ ] Di chuyển resource `core:designsystem`.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Smoke test thủ công toàn bộ UI/theme.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-009-migrate-remoteconfig-designsystem

---

# Pull Request

pull-requests/PR-009/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: kiểm tra theme sáng/tối trên toàn bộ màn hình, xác nhận không có màu/kích thước lệch.

---

# Deliverables

- Source + test `core:remote-config` trong `app`.
- Resource `core:designsystem` trong `app/src/main/res/`.

---

# Risks

- Đây là lần đầu `app` sở hữu `themes.xml` — rủi ro cao nhất là theme không áp dụng đúng do
  merge sai `parent` style hoặc thiếu attribute; kiểm tra kỹ bằng cách so sánh side-by-side với
  bản trước migrate.

---

# Rollback consideration

Revert PR-009; khôi phục `project(":core:remote-config")`/`project(":core:designsystem")`; 2
module cũ vẫn nguyên trên đĩa.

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

TODO (2026-08-05, Planning Agent — chờ TASK-006/008 DONE)
