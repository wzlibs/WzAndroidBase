# TASK-010: Migrate `core:common` (module cuối cùng)

Priority: P0 · Depends on: TASK-002, TASK-006, TASK-007, TASK-008, TASK-009

---

# Objective

Di chuyển toàn bộ source, test của `core:common` vào `app`. Module cuối cùng của đợt migrate
(Wave 4, xem TASK-001 mục 1) — sau Task này, `app/build.gradle.kts` không còn `project(...)`
dependency nào tới `core/*`/`feature/*`. `core:common` bị nhiều module nhất phụ thuộc (13 module —
xem TASK-001 mục 1) nên chỉ an toàn migrate sau khi TẤT CẢ module khác đã vào `app`.

---

# Scope

- Di chuyển source `core:common` (`ApiResult`, `AppError`, `ApplicationScope`, `AuthInterfaces`,
  `BaseViewModel`, `ConnectivityMonitor`, `di/CommonModule`, `DispatcherProvider`, `LogcatLogger`,
  `Logger`, `Navigator`/`NavTarget`, `PremiumGate`, `UiEvent`, `UiState`) + test vào `app`.
- Merge `AndroidManifest.xml`: xác nhận `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />`
  vẫn có trong merged manifest sau khi source chuyển vào `app`.
- `app/build.gradle.kts`: xoá `project(":core:common")` — dòng `project(...)` cuối cùng còn lại;
  thêm `androidx-lifecycle-viewmodel-ktx`, `kotlinx-coroutines-core`,
  `kotlinx-coroutines-android` nếu `app` chưa khai.

---

# Out of Scope

- Không đổi `NavTarget`/`Navigator` interface, không đổi `AppNavigator`.
- Không xoá module `core/common` khỏi `settings.gradle.kts` (dành cho TASK-011).

---

# Acceptance Criteria

- Build/test PASS toàn bộ.
- `app/build.gradle.kts` không còn bất kỳ dòng `project(":core:...")`/`project(":feature:...")`
  nào.
- Toàn bộ luồng app hoạt động đúng như trước — smoke test toàn diện (Task cuối cùng đụng hành vi
  runtime trước khi sang cleanup).
- `ACCESS_NETWORK_STATE` permission vẫn có trong merged manifest. Module `core/common` vẫn còn
  trên đĩa.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew check
./gradlew bundleRelease
```

`bundleRelease` để xác nhận R8/minify vẫn hoạt động đúng với toàn bộ code trong 1 module.

Thủ công: cài lại app từ đầu (`adb shell pm clear com.wz.base` trước — xem lưu ý ở TASK-005 về
`allowBackup`), chạy qua toàn bộ luồng splash → ad → language → onboarding → home → settings →
xác nhận billing connect không crash.

---

# Risks

- Module bị phụ thuộc nhiều nhất — rủi ro duplicate-class/unresolved-reference cao nếu có module
  nào bị bỏ sót vẫn khai `project(":core:common")`. Kiểm tra
  `grep -rn "project(\":core" --include=build.gradle.kts .` trước khi bắt đầu — chỉ được xuất
  hiện trong `core/*`'s own `build.gradle.kts`, KHÔNG còn trong `app/build.gradle.kts`.
- R8/minify có thể cần rule mới nếu class trong `common` bị obfuscate khác đi.

---

# Log

_(chưa có mục nào)_
