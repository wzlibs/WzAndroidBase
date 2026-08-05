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

_(chưa có mục nào)_
