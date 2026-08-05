# Task

## Basic Information

### Task ID

TASK-011

### Title

Cleanup: xoá module cũ, `project(...)` deps, entry `settings.gradle.kts`, dọn build-logic/version catalog không dùng

### Type

chore

### Priority

P0

### Sprint

SPRINT-005

### Status

TODO

### Assignee

Implementation Agent

---

# Objective

Xoá toàn bộ 15 module cũ (`core/*`, `feature/*`) khỏi repo sau khi đã xác nhận toàn bộ source đã
migrate và verify thành công qua TASK-002 → TASK-010. Dọn `settings.gradle.kts`, version catalog,
và đánh giá lại `build-logic`.

---

# Background

Theo yêu cầu refactor: "chỉ tạo task cleanup cuối cùng để xoá module cũ" — đây là Task duy nhất
được phép xoá module, chỉ mở sau khi TẤT CẢ Task migrate (TASK-002 → TASK-010) đã DONE và verify.
Đây là hành động **khó đảo ngược** (xoá thư mục) — Planning Agent xác nhận qua review trước khi
Implementation Agent thực thi, và không dùng lệnh git phá huỷ ngoài `git rm`/commit thông thường.

---

# Scope

- Xoá thư mục: `core/common`, `core/designsystem`, `core/ui`, `core/network`, `core/datastore`,
  `core/database`, `core/ads`, `core/billing`, `core/remote-config`, `core/analytics`,
  `core/update`, `feature/splash`, `feature/onboarding`, `feature/home`, `feature/settings`
  (dùng `git rm -r` để giữ lịch sử, không dùng `rm -rf` trực tiếp).
- Sửa `settings.gradle.kts`: xoá 15 dòng `include(":core:...")`/`include(":feature:...")`, chỉ
  giữ lại `include(":app")`.
- Dọn `gradle/libs.versions.toml`: rà soát alias không còn dùng ở đâu (vd. nếu có alias trùng lặp
  phát sinh trong quá trình migrate) — **không xoá alias nào còn được `app/build.gradle.kts`
  dùng**, chỉ xoá nếu xác nhận 100% không còn reference.
- Đánh giá `build-logic/convention/build.gradle.kts`: `wz.android.library` không còn consumer
  (không còn module `library` nào ngoài `app` là `application`) — theo ADR-001, **không bắt buộc
  xoá**; nếu Planning Agent xác nhận không cần cho tương lai gần, có thể xoá đăng ký plugin
  `androidLibrary` (không xoá cả `build-logic`). Ghi rõ quyết định giữ/xoá vào
  `docs/workflow/DECISIONS.md` (cập nhật ADR-001, không tạo ADR mới) trước khi thực hiện.
- Cập nhật `docs/PROJECT_STATUS.md`: ghi nhận hoàn tất migrate single-module.

---

# Out of Scope

- Không xoá `build-logic` (giữ nguyên theo ADR-001, chỉ đánh giá plugin `wz.android.library`).
- Không đổi hành vi ứng dụng, không refactor code trong `app`.
- Không xoá `google-services.json.example`, `keystore.properties.example`, hay bất kỳ file cấu
  hình không liên quan tới module Gradle.

---

# Dependencies

- TASK-002, TASK-003, TASK-004, TASK-005, TASK-006, TASK-007, TASK-008, TASK-009, TASK-010 (TẤT
  CẢ phải DONE).

---

# Acceptance Criteria

- `settings.gradle.kts` chỉ còn `include(":app")`.
- Không còn thư mục `core/*`, `feature/*` nào trong repo (đã `git rm`).
- `app/build.gradle.kts` không còn dòng `project(...)` nào.
- `./gradlew clean assembleDebug`, `./gradlew check`, `./gradlew bundleRelease` PASS từ trạng
  thái single-module hoàn toàn.
- `grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .` không còn kết
  quả nào.
- `docs/workflow/DECISIONS.md` (ADR-001) đã ghi rõ quyết định cuối cùng về `wz.android.library`
  plugin (giữ hay xoá, kèm lý do).

---

# Implementation Notes

- Thứ tự thực hiện khuyến nghị: (1) xác nhận build xanh ở trạng thái hiện tại (trước khi xoá gì),
  (2) xoá `include(...)` trong `settings.gradle.kts` trước, build lại — nếu vẫn xanh nghĩa là
  `app` thực sự không còn phụ thuộc module nào, (3) sau đó mới `git rm -r` từng thư mục module,
  (4) build lại lần cuối để chắc chắn không có gì tham chiếu tới đường dẫn cũ (vd. script CI,
  `.gitignore`, tài liệu).
- Kiểm tra `config/detekt/detekt.yml` và root `build.gradle.kts` (`subprojects { pluginManager
  .withPlugin(...) }`) không còn giả định có module `core/`/`feature/` nào — logic hiện tại áp
  dụng theo plugin ID (`com.android.library`/`com.android.application`), không theo đường dẫn,
  nên không cần sửa, chỉ xác nhận.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Xoá `include(...)` trong `settings.gradle.kts`, build lại để xác nhận `app` tự đủ.
- [ ] `git rm -r` từng module cũ.
- [ ] Dọn version catalog nếu có alias thừa.
- [ ] Đánh giá + ghi quyết định về `wz.android.library` vào ADR-001.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Cập nhật `docs/PROJECT_STATUS.md`.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

refactor/task-011-cleanup-old-modules

---

# Pull Request

pull-requests/PR-011/

---

# Verification

```bash
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew check
./gradlew bundleRelease
grep -rn "project(\":core\|project(\":feature" --include=build.gradle.kts .
```

Lệnh `grep` cuối phải trả về rỗng (không còn reference nào).

---

# Deliverables

- `settings.gradle.kts` chỉ include `:app`.
- 15 thư mục module cũ đã xoá khỏi working tree (vẫn còn trong git history).
- ADR-001 cập nhật quyết định về `wz.android.library`.
- `docs/PROJECT_STATUS.md` cập nhật.

---

# Risks

- Xoá nhầm hoặc thiếu sót khiến build vỡ mà không phát hiện ngay (nếu skip bước build-lại-từng-
  bước ở Implementation Notes) — đã ghi rõ thứ tự an toàn để giảm rủi ro.
- Đây là hành động khó đảo ngược trên working tree (dù git history vẫn giữ) — Planning Agent
  review kỹ trước khi Approve/Merge, đối chiếu đúng với tất cả Task migrate đã DONE.

---

# Rollback consideration

`git rm` giữ lịch sử trong git — revert PR-011 khôi phục toàn bộ 15 module cũ + entries
`settings.gradle.kts` về trạng thái trước cleanup. Không dùng lệnh xoá phá huỷ lịch sử
(`rm -rf` ngoài git, `git filter-branch`, v.v.).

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

TODO (2026-08-05, Planning Agent — chờ toàn bộ TASK-002 → TASK-010 DONE)
