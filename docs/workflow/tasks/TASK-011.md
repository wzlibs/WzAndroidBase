# TASK-011: Cleanup — xoá module cũ, `project(...)` deps, entry `settings.gradle.kts`

Priority: P0 · Depends on: TASK-002, TASK-003, TASK-004, TASK-005, TASK-006, TASK-007, TASK-008, TASK-009, TASK-010

---

# Objective

Xoá toàn bộ 15 module cũ (`core/*`, `feature/*`) khỏi repo sau khi đã xác nhận toàn bộ source đã
migrate và verify thành công qua TASK-002 → TASK-010. Dọn `settings.gradle.kts`, version catalog,
đánh giá lại `build-logic`. Đây là Task **duy nhất** được phép xoá module — hành động khó đảo
ngược trên working tree (dù git history vẫn giữ), review kỹ trước khi merge.

---

# Scope

- Xoá thư mục 15 module cũ bằng `git rm -r` (giữ lịch sử, không dùng `rm -rf`).
- Sửa `settings.gradle.kts`: xoá 15 dòng `include(...)`, chỉ giữ `include(":app")`.
- Dọn `gradle/libs.versions.toml`: chỉ xoá alias xác nhận 100% không còn reference trong
  `app/build.gradle.kts`.
- Đánh giá `wz.android.library` plugin trong `build-logic` (không còn consumer sau cleanup) —
  không bắt buộc xoá; nếu xoá, ghi quyết định vào ADR-001 (cập nhật, không tạo ADR mới). Không xoá
  `build-logic` (giữ theo ADR-001).
- Cập nhật `docs/PROJECT_STATUS.md`: ghi nhận hoàn tất migrate single-module.

---

# Out of Scope

- Không xoá `build-logic`.
- Không đổi hành vi ứng dụng, không refactor code trong `app`.
- Không xoá file cấu hình không liên quan tới module Gradle (`google-services.json.example`, v.v.).

---

# Acceptance Criteria

- `settings.gradle.kts` chỉ còn `include(":app")`. Không còn thư mục `core/*`/`feature/*` nào.
- `app/build.gradle.kts` không còn dòng `project(...)` nào.
- `./gradlew clean assembleDebug`, `./gradlew check`, `./gradlew bundleRelease` PASS.
- `grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .` rỗng.
- ADR-001 đã ghi rõ quyết định về `wz.android.library`.

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew check
./gradlew bundleRelease
grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .
```

Thứ tự khuyến nghị: (1) xác nhận build xanh trước khi xoá gì, (2) xoá `include(...)` trong
`settings.gradle.kts` trước, build lại, (3) `git rm -r` từng module, (4) build lại lần cuối.

---

# Risks

- Xoá nhầm/thiếu sót khiến build vỡ mà không phát hiện ngay nếu bỏ qua thứ tự build-lại-từng-bước.
- Hành động khó đảo ngược trên working tree — review kỹ trước khi merge.

---

# Log

### 2026-08-05 — Implementation Agent — Implemented
- Commit: 67d013d (branch `task-011-cleanup`)
- Build: PASS (`./gradlew clean assembleDebug`)
- Test: PASS (78 tests / 21 classes — toàn bộ test đã migrate vẫn chạy trong `app`);
  `./gradlew check` PASS
- `bundleRelease`: PASS (R8/minify OK — 1m46s)
- `grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .`: rỗng
- Notes:
  - Xoá toàn bộ 15 module cũ (`core/*` 11 + `feature/*` 4) bằng `git rm -r` (chỉ còn các file
    `build.gradle.kts` rỗng + `core/ui/.editorconfig`); xoá luôn thư mục rỗng `core/`/`feature/`.
  - `settings.gradle.kts`: xoá 15 dòng `include(...)`, chỉ còn `include(":app")`.
  - Version catalog (`gradle/libs.versions.toml`): xoá 10 alias library không còn reference
    (`androidx-navigation-fragment-ktx`, `androidx-navigation-ui-ktx`, `kotlinx-serialization-json`,
    `androidx-room-runtime`, `androidx-room-ktx`, `androidx-room-compiler`, `hilt-android`,
    `hilt-compiler`, `hilt-android-testing`, `androidx-test-runner`), 2 version (`navigation`,
    `kotlinxSerializationJson`) và 1 plugin alias (`kotlin-android`). Giữ `android-library` (root
    `build.gradle.kts` còn `apply false`).
  - **`wz.android.library` plugin đã XOÁ:** không còn consumer sau cleanup; xoá
    `WzAndroidLibraryConventionPlugin.kt` + đăng ký `androidLibrary`. Quyết định ghi vào ADR-001
    (cập nhật, không tạo ADR mới). `build-logic` giữ nguyên.
  - `docs/PROJECT_STATUS.md`: ghi nhận hoàn tất migrate single-module (header trạng thái mới + lưu
    ý module mô tả trong file là lịch sử).
  - Build/test/bundleRelease đều xanh sau từng bước xoá (tuân theo thứ tự khuyến nghị trong Task).
  - Smoke test thủ công toàn diện không chạy được trong CLI — cần Planning Agent/người dùng xác
    nhận trên device/emulator.

### 2026-08-05 — Planning Agent — Reviewed
- Verify độc lập: `clean assembleDebug` PASS (14s), `testDebugUnitTest` PASS, `check` PASS (31s,
  ktlint/detekt/lint đều xanh), `bundleRelease` PASS (1m11s, AAB 9.5 MB — không phình bất thường).
- `grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .`: rỗng (xác nhận
  lại độc lập, khớp báo cáo).
- `ls core feature`: cả hai thư mục không còn tồn tại trên đĩa.
- Diff đối chiếu `master...task-011-cleanup` (24 file): khớp 100% báo cáo — xoá 15
  `build.gradle.kts` module cũ + `core/ui/.editorconfig`, `build-logic/convention/build.gradle.kts`
  bỏ đăng ký `androidLibrary`, xoá `WzAndroidLibraryConventionPlugin.kt`, `settings.gradle.kts` chỉ
  còn `include(":app")`, `gradle/libs.versions.toml` xoá đúng 10 alias + 2 version + 1 plugin alias
  không còn reference trong `app/build.gradle.kts` (xác nhận lại bằng `grep -n "libs\." app/build.gradle.kts`).
  `docs/workflow/DECISIONS.md` (ADR-001) đã ghi rõ quyết định xoá `wz.android.library`, giữ
  `build-logic`.
- `docs/PROJECT_STATUS.md`: đã cập nhật trạng thái kiến trúc SINGLE-MODULE + lưu ý mô tả module cũ
  trong file là lịch sử.
- Smoke test thủ công trên device thật (`7DXK6H95X85PJ7FM`): `installDebug` + `pm clear` + launch
  từ launcher. Splash giữ ổn định, chuyển đúng sang LanguageSelectionActivity trong vòng 1s (không
  có quảng cáo/độ trễ splash ở lần chạy này — phù hợp vì đây không phải Task đổi logic runtime),
  không crash. Kiểm tra `logcat -b crash` rỗng, không có log `FATAL EXCEPTION` nào của
  `com.wz.base` trong log lỗi (chỉ có noise từ SDK quảng cáo, không liên quan).
- Findings: không có.
- Verdict: APPROVED.

### 2026-08-05 — Planning Agent — Merged
- Merge commit: `git merge --no-ff` vào nhánh hiện tại (branch không có xung đột với cấu trúc
  workflow hiện hành — merge trực tiếp bình thường).
- Notes: Hoàn tất xoá toàn bộ 15 module Gradle cũ khỏi working tree (lịch sử vẫn còn trong git).
  Repo giờ là single-module thực sự (`settings.gradle.kts` chỉ `include(":app")`). TASK-012 (kiểm
  tra toàn diện cuối cùng) là Task duy nhất còn lại trong Backlog.
