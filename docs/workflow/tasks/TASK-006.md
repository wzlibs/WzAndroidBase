# TASK-006: Migrate `core:datastore` + `core:ui`

Priority: P1 · Depends on: TASK-003, TASK-004, TASK-005

---

# Objective

Di chuyển toàn bộ source, resource, test của `core:datastore` và `core:ui` vào `app`, giữ nguyên
hành vi (BaseActivity/BaseFragment, BaseAdapter, LocaleDelegate, PreferencesStore, EncryptedStore,
AuthPreferences, SettingsRepository). Module mở đầu Wave 2 (an toàn vì cả 4 `feature/*` đã migrate
— xem wave-plan TASK-001 mục 1).

---

# Scope

- Di chuyển source + test 2 module vào `app` (bao gồm `BaseAdapterTest` — cần Robolectric).
- `app/build.gradle.kts`: xoá 2 dòng `project(...)`; thêm `androidx-datastore-preferences`,
  `androidx-security-crypto`, `androidx-swiperefreshlayout`, `androidx-lifecycle-livedata-ktx`,
  test dep `robolectric`/`androidx-test-core`.
- Nếu `core:ui` có `.editorconfig` riêng (tắt rule ktlint cho pattern `_binding` backing
  property), mang cấu hình đó theo khi merge vào `app` — nếu không `ktlintCheck` sẽ FAIL đúng ở
  những file trước đây được rule đó cho phép.

---

# Out of Scope

- Không đụng `core:common`, `core:designsystem`, `core:update`, `core:ads`, `core:remote-config`.
- Không đổi `LocaleDelegate` logic, DataStore key.
- Không xoá module cũ khỏi `settings.gradle.kts`.

---

# Acceptance Criteria

- Build/test PASS, bao gồm `BaseAdapterTest` (Robolectric) chạy trong `app`.
- Toàn bộ màn hình đã migrate vẫn hoạt động đúng (dùng chung `BaseActivity`/`BaseFragment`).
- Theme/locale vẫn áp dụng đúng.
- Không còn `project(":core:datastore")`/`project(":core:ui")` trong `app/build.gradle.kts`.
  Module cũ vẫn còn trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew check
```

---

# Log

Task DONE trước khi áp dụng quy trình workflow rút gọn — xem `git log --grep TASK-006` /
`git show 67badc6` để biết chi tiết triển khai/review/merge (52 test PASS, toàn bộ file di chuyển
là rename thuần 100%, review APPROVED).
