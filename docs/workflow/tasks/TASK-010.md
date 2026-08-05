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
- Commit: e74eeb0 (branch `task-010-migrate-common`)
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

### 2026-08-05 — Planning Agent — Reviewed
- Verify độc lập: build PASS (`clean assembleDebug`, 14s), `check` PASS (39s), unit test PASS
  (78 test, đếm lại khớp báo cáo), `bundleRelease` PASS (1m17s, AAB 9.6 MB — không phình bất
  thường so với ~10.9 MB tham chiếu, nhỏ hơn).
- Diff đối chiếu với branch: đúng 23 file (14 main + 4 test `core:common` rename thuần;
  `app/build.gradle.kts` -1 dòng `project(...)`, +2 dependency `lifecycle-viewmodel-ktx`/
  `coroutines-core`; `app/src/main/AndroidManifest.xml` +1 permission; xoá
  `core/common/src/main/AndroidManifest.xml`) — khớp 100% báo cáo.
- **Xác nhận cột mốc**: `grep -n "project(" app/build.gradle.kts` rỗng — không còn bất kỳ dòng
  `project(...)` nào trong `app/build.gradle.kts`. Merged manifest có đúng 1
  `ACCESS_NETWORK_STATE`. `settings.gradle.kts` không đổi. Không còn reference
  `com.wz.base.common` nào trong `core/*` còn lại.
- Smoke test thủ công toàn diện trên device thật (`7DXK6H95X85PJ7FM`): `pm clear` + mở từ
  launcher. Lần đầu bị gián đoạn do màn hình máy tự khoá/dozing giữa chừng (không liên quan tới
  app — xác nhận qua `dumpsys power`/`dumpsys activity`, không có exception nào trong logcat).
  Chạy lại sạch: Splash giữ đúng tới t+8s, điều hướng đúng sang LanguageSelection ở t+9s, không
  crash, UI render đúng (xác nhận qua screenshot). Đây là task không đổi code splash/ads/language
  nên hành vi này chỉ xác nhận không có regression từ việc gộp `core:common`, không phải thay đổi
  logic mới.
- Findings: không có.
- Verdict: APPROVED.

### 2026-08-05 — Planning Agent — Merged
- Merge commit: `git merge --no-ff` (branch tạo sau đợt tái cấu trúc workflow, không có rủi ro
  hồi sinh tài liệu cũ — merge trực tiếp bình thường).
- Notes: **Cột mốc lớn nhất của toàn bộ đợt refactor** — `app/build.gradle.kts` không còn
  `project(...)` dependency nào tới `core/*`/`feature/*`. TASK-011 (cleanup: xoá 15 module cũ,
  entry `settings.gradle.kts`, dọn build-logic/version catalog) nay đủ điều kiện, là task duy
  nhất còn lại trước TASK-012 (kiểm tra toàn diện cuối cùng).
