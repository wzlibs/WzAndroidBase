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

### 2026-08-05 — Implementation Agent — Implemented
- Commit: (sẽ cập nhật sau khi commit) (branch `task-010-migrate-common`)
- Build: PASS (`./gradlew clean assembleDebug`)
- Test: PASS (78 tests — 16 common mới [ApiResult 6, AppError 4, BaseViewModel 4,
  DefaultDispatcherProvider 2], cộng 62 trước đó; `./gradlew check`, ktlint, detekt đều PASS)
- `bundleRelease`: PASS (R8/minify hoạt động đúng với toàn bộ code trong 1 module — 1m47s)
- Notes:
  - Di chuyển toàn bộ `core:common` (14 file main + 4 test) bằng `git mv`, giữ nguyên package
    `com.wz.base.common` + `com.wz.base.common.di` và nội dung.
  - Manifest: thêm `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />`
    vào `app/src/main/AndroidManifest.xml`; verify merged manifest có đúng 1 lần khai báo
    permission này.
  - `app/build.gradle.kts`: xoá `project(":core:common")` — **dòng `project(...)` cuối cùng đã hết**;
    thêm `androidx-lifecycle-viewmodel-ktx` và `kotlinx-coroutines-core` (app trước đó chỉ có
    `kotlinx-coroutines-android`, thiếu 2 dependency này mà module common từng khai `api`).
  - Xác nhận trước khi migrate: các tham chiếu `project(":core:common")` còn lại chỉ nằm trong
    `build.gradle.kts` của chính các module rỗng cũ (không còn trong `app/build.gradle.kts`) —
    không còn module nào khác compile-time phụ thuộc common ngoài app.
  - Không cần sửa import R/ViewBinding (common không có resource XML).
  - Không đổi `NavTarget`/`Navigator`/`AppNavigator`, không đổi interface nào.
  - Module `core/common` cũ còn trên đĩa (chỉ còn `build.gradle.kts`), `settings.gradle.kts` không
    đổi (dọn ở TASK-011).
  - Smoke test thủ công toàn diện (luồng splash → ad → language → onboarding → home → settings +
    billing connect) không chạy được trong CLI — cần Planning Agent/người dùng xác nhận trên
    device/emulator theo mục Verification.
  - Ghi chú ngoài phạm vi: `docs/workflow/WORKFLOW.md` có thay đổi không thuộc Task này (đổi tên
    command sang tiếng Việt) đang nằm trong working tree — không đưa vào commit của TASK-010.
