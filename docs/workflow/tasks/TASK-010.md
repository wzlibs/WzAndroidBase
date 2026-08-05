# Task

## Basic Information

### Task ID

TASK-010

### Title

Migrate `core:common` (module cuối cùng)

### Type

refactor

### Priority

P0

### Sprint

SPRINT-004

### Status

TODO

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, test của `core:common` vào `app`. Đây là module cuối cùng của đợt
migrate (Wave 4) — sau Task này, `app` không còn `project(...)` dependency nào tới `core/*`/
`feature/*`.

---

# Background

`core:common` là module nền tảng bị nhiều module khác phụ thuộc nhất (13 module: 9 module
`core/*` + 4 module `feature/*`, xem bảng đầy đủ ở TASK-001). Theo wave-plan
TASK-001, chỉ an toàn migrate sau khi TẤT CẢ các module còn lại đã chuyển vào `app` — nếu không,
sẽ xảy ra duplicate-class giữa source `common` vừa copy vào `app` và class `common` lọt vào
transitively qua module chưa migrate. Tại thời điểm Task này bắt đầu (sau TASK-002, TASK-006,
TASK-007, TASK-008, TASK-009 DONE), không còn module Gradle nào khác (ngoài `app`) khai
`project(":core:common")`.

---

# Scope

- Di chuyển source: `core/common/src/main/java/com/wz/base/common/**` →
  `app/src/main/java/com/wz/base/common/**` (bao gồm `ApiResult`, `AppError`, `ApplicationScope`,
  `AuthInterfaces`, `BaseViewModel`, `ConnectivityMonitor`, `di/CommonModule`,
  `DispatcherProvider`, `LogcatLogger`, `Logger`, `Navigator`/`NavTarget`, `PremiumGate`,
  `UiEvent`, `UiState`); test → `app/src/test/java/...`.
- Merge `AndroidManifest.xml`: `core:common` khai `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />`
  — xác nhận `app`'s manifest merge kết quả (đã có permission này qua merge trước đó từ
  `core:common` module cũ; sau khi source chuyển vào `app`, `app/src/main/AndroidManifest.xml`
  cần khai permission này trực tiếp nếu manifest merger không còn tự động thêm — kiểm tra bằng
  merged manifest trong `app/build/intermediates/merged_manifest/`).
- `app/build.gradle.kts`: xoá `implementation(project(":core:common"))` — đây là dòng
  `project(...)` cuối cùng trỏ tới `core/*`/`feature/*` trong `app/build.gradle.kts`. Thêm trực
  tiếp `androidx-lifecycle-viewmodel-ktx`, `kotlinx-coroutines-core`,
  `kotlinx-coroutines-android` nếu `app` chưa khai (kiểm tra trùng trước khi thêm).

---

# Out of Scope

- Không đổi `NavTarget`/`Navigator` interface, không đổi `AppNavigator` (đã ở `app` từ đầu, chỉ
  cần xác nhận vẫn compile đúng sau khi `Navigator`/`NavTarget` đổi vị trí vật lý — package
  không đổi nên import trong `AppNavigator.kt` không cần sửa).
- Không xoá module `core/common` khỏi `settings.gradle.kts` (dành cho TASK-011).

---

# Dependencies

- TASK-002, TASK-006, TASK-007, TASK-008, TASK-009 (tất cả phải DONE).

---

# Acceptance Criteria

- Build/test PASS toàn bộ.
- `app/build.gradle.kts` không còn bất kỳ dòng `implementation(project(":core:..."))` hoặc
  `implementation(project(":feature:..."))` nào.
- Toàn bộ luồng app (splash → language → onboarding → home → settings, theme, locale, ads,
  billing connect, remote config refresh) hoạt động đúng như trước — smoke test toàn diện (đây
  là Task cuối cùng đụng tới hành vi runtime trước khi sang cleanup).
- `ACCESS_NETWORK_STATE` permission vẫn có trong merged manifest.
- Module `core/common` vẫn còn trên đĩa.

---

# Implementation Notes

- Đây là Task rủi ro tổng hợp cao nhất vì `common` là nền tảng của toàn bộ app (`BaseViewModel`,
  `ApiResult`, `DispatcherProvider` được dùng ở khắp nơi) — mọi lỗi ở đây ảnh hưởng toàn app.
  Khuyến nghị chạy full test suite + smoke test kỹ hơn bình thường trước khi tạo PR.
- Sau Task này, `app/build.gradle.kts` chỉ còn dependency trực tiếp tới thư viện ngoài (AndroidX,
  Hilt, Retrofit, Room, adflow, billing_library, ...) — không còn `project(...)` nào. Đây là điều
  kiện tiên quyết để TASK-011 (cleanup) có thể xoá `settings.gradle.kts` entries an toàn.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source `core:common`.
- [ ] Xác nhận merged manifest giữ đúng permission.
- [ ] Cập nhật `app/build.gradle.kts` (xoá dòng `project(...)` cuối cùng).
- [ ] Build thành công.
- [ ] Test thành công (full suite).
- [ ] Smoke test toàn diện toàn bộ luồng app.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-010-migrate-common

---

# Pull Request

pull-requests/PR-010/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew check
./gradlew bundleRelease
```

`bundleRelease` chạy thêm để xác nhận R8/minify vẫn hoạt động đúng với toàn bộ code giờ nằm
trong 1 module (đối chiếu với kết quả P4 trong `docs/PROJECT_STATUS.md`: build AAB xanh,
minify + shrink).

Thủ công: cài lại app từ đầu (`adb uninstall` trước), chạy qua toàn bộ luồng: splash → ad →
language → onboarding → home → settings (theme/locale/update/rate) → xác nhận billing connect
không crash (log Logcat).

---

# Deliverables

- Source + test `core:common` trong `app`.
- `app/build.gradle.kts` không còn `project(...)` dependency nào tới module cũ.
- Kết quả `bundleRelease` xanh.

---

# Risks

- Đây là module bị phụ thuộc nhiều nhất — rủi ro duplicate-class hoặc unresolved reference cao
  nếu có module nào đó (bị bỏ sót) vẫn còn khai `project(":core:common")` (vd. quên xoá ở TASK
  trước) — kiểm tra bằng `grep -rn "project(\":core" --include=build.gradle.kts .` trước khi bắt
  đầu, phải chỉ còn xuất hiện trong `core/*`'s own `build.gradle.kts` (không tính) và KHÔNG còn
  trong `app/build.gradle.kts`.
- R8/minify có thể cần rule mới nếu class trong `common` bị obfuscate khác đi do đổi vị trí gói —
  kiểm tra bằng `bundleRelease` như Verification.

---

# Rollback consideration

Revert PR-010; khôi phục `project(":core:common")`; module cũ vẫn nguyên trên đĩa. Đây là Task
migrate cuối cùng — rollback về trạng thái "vẫn còn multi-module" hoàn toàn khả thi vì chưa có
Task nào xoá module cũ.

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

TODO (2026-08-05, Planning Agent — chờ TASK-002/006/007/008/009 DONE)
