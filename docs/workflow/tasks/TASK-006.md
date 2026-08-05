# Task

## Basic Information

### Task ID

TASK-006

### Title

Migrate `core:datastore` + `core:ui`

### Type

refactor

### Priority

P1

### Sprint

SPRINT-006

### Status

READY

### Assignee

Implementation Agent

---

# Objective

Di chuyển toàn bộ source, resource, test của `core:datastore` và `core:ui` vào `app`, giữ nguyên
hành vi (BaseActivity/BaseFragment lifecycle, BaseAdapter, LocaleDelegate, PreferencesStore,
EncryptedStore, AuthPreferences, SettingsRepository).

---

# Background

Theo wave-plan TASK-001: `core:datastore` và `core:ui` chỉ còn `app` phụ thuộc **sau khi** toàn
bộ 4 `feature/*` đã migrate (TASK-003, TASK-004, TASK-005 DONE). Trước đó, các module feature còn
tồn tại độc lập vẫn khai `project(":core:datastore")`/`project(":core:ui")` — nếu migrate 2
module này sớm hơn sẽ gây duplicate class ở các feature chưa migrate. `core:ui` còn phụ thuộc
`core:common`/`core:designsystem` (chưa migrate, giữ nguyên module riêng ở Task này).

---

# Scope

- Di chuyển source: `core/datastore/src/main/java/com/wz/base/datastore/**` →
  `app/src/main/java/com/wz/base/datastore/**`; `core/ui/src/main/java/com/wz/base/ui/**` →
  `app/src/main/java/com/wz/base/ui/**`. Test tương ứng → `app/src/test/java/...` (bao gồm
  `BaseAdapterTest` — cần Robolectric, xác nhận `app`'s test config hỗ trợ Robolectric giống
  `core:ui` trước đây — `testOptions.unitTests.isReturnDefaultValues = true` đã có sẵn qua
  convention plugin, kiểm tra thêm `robolectric.properties`/SDK config nếu cần).
- `core:datastore`, `core:ui` không có `AndroidManifest.xml` nội dung đặc biệt (rỗng) — không
  cần merge manifest.
- `app/build.gradle.kts`: xoá `implementation(project(":core:datastore"))`,
  `implementation(project(":core:ui"))`; thêm trực tiếp dependency 2 module từng khai
  (`androidx-datastore-preferences`, `androidx-security-crypto`, `androidx-swiperefreshlayout`,
  `androidx-lifecycle-livedata-ktx`; các dependency khác như `appcompat`/`fragment-ktx`/
  `activity-ktx`/`recyclerview`/`lifecycle-viewmodel-ktx`/`lifecycle-runtime-ktx`/`material` đã
  có sẵn ở `app`, không thêm trùng); test dependency `robolectric`, `androidx-test-core`.
- Sửa import R/ViewBinding nếu phát sinh (BaseActivity/BaseFragment dùng generic ViewBinding qua
  reflection, không tham chiếu R trực tiếp — rủi ro thấp, nhưng vẫn kiểm tra theo lỗi compiler).

---

# Out of Scope

- Không đụng `core:common`, `core:designsystem`, `core:update`, `core:ads`, `core:remote-config`.
- Không đổi `LocaleDelegate` logic, không đổi DataStore key.
- Không xoá module `core/datastore`, `core/ui` khỏi `settings.gradle.kts`.

---

# Dependencies

- TASK-003, TASK-004, TASK-005 (cả 3 phải DONE).

---

# Acceptance Criteria

- Build/test PASS, bao gồm `BaseAdapterTest` (Robolectric) chạy được trong `app`.
- Toàn bộ 4 màn hình (Splash, LanguageSelection, Onboarding, Home, Settings) vẫn hoạt động đúng
  qua smoke test thủ công (dùng chung `BaseActivity`/`BaseFragment` vừa migrate).
- Theme (Light/Dark/System) và locale (`LocaleDelegate`) vẫn áp dụng đúng.
- Không còn `project(":core:datastore")`/`project(":core:ui")` trong `app/build.gradle.kts`.
- 2 module cũ vẫn còn trên đĩa.

---

# Implementation Notes

- Kiểm tra kỹ `BaseActivity`/`BaseFragment` không có reference cứng tới package cũ nào khác ngoài
  `com.wz.base.common` (đã xác nhận qua đọc source: chỉ import `com.wz.base.common.UiEvent`).
- `SettingsRepository` (trong `core:datastore`) được `feature:settings` (đã ở `app` từ TASK-004)
  sử dụng — xác nhận reference vẫn resolve đúng sau khi cả 2 cùng nằm trong `app`.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Di chuyển source `core:datastore` + `core:ui`.
- [ ] Cập nhật `app/build.gradle.kts`.
- [ ] Sửa import nếu compiler báo lỗi.
- [ ] Build thành công.
- [ ] Test thành công (bao gồm Robolectric).
- [ ] Smoke test thủ công toàn bộ màn hình hiện có.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-006-migrate-datastore-ui

---

# Pull Request

pull-requests/PR-006/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

Thủ công: chạy lại toàn bộ luồng app (splash → language → onboarding → home → settings), đổi
theme/locale, xác nhận không có màn hình nào crash hoặc mất style.

---

# Deliverables

- Source + test `core:datastore`, `core:ui` trong `app`.

---

# Risks

- `core:ui` là module nền tảng UI cho toàn bộ feature đã migrate — lỗi ở đây ảnh hưởng toàn app,
  cần smoke test kỹ hơn các Task trước.
- Robolectric test có thể cần cấu hình thêm khi chạy chung với các test khác trong `app` (SDK
  target, `@Config`) — kiểm tra log lỗi cụ thể nếu test fail thay vì đoán.

---

# Rollback consideration

Revert PR-006; khôi phục `project(":core:datastore")`/`project(":core:ui")`; 2 module cũ vẫn
nguyên trên đĩa.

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

TODO → READY (2026-08-05, Planning Agent — TASK-003/004/005 MERGED/DONE, toàn bộ feature/* Wave 1 hoàn tất)
