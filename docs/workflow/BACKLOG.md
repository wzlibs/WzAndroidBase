# Project Backlog

Nguồn dữ liệu duy nhất (Single Source of Truth) về trạng thái toàn bộ dự án — mọi Task chỉ có một
trạng thái, và trạng thái đó chỉ sống ở đây (không lặp lại trong `tasks/TASK-xxx.md`, xem
WORKFLOW.md §3).

Backlog chỉ quản lý ID / Title / Priority / Status / Depends On / link tới Task. Mô tả chi tiết
(Objective, Scope, Acceptance Criteria, Log build/test/review) nằm trong file riêng ở
`docs/workflow/tasks/TASK-xxx.md`.

---

# Rules

Planning Agent: tạo Task, đổi Priority, đổi Status, đóng Task, đánh dấu BLOCKED, xoá Task chưa
triển khai nếu cần.

Implementation Agent: chỉ đọc Backlog để biết Task nào đang giao cho mình (`IN_PROGRESS`); khi
xong, tự chuyển Task đó sang `IN_REVIEW`. Không được sửa gì khác trong Backlog.

Priority: `P0` (khẩn cấp, làm trước) · `P1` (quan trọng) · `P2` (bình thường) · `P3` (có thể sau).

Status: `TODO` · `IN_PROGRESS` · `IN_REVIEW` · `DONE` · `BLOCKED` — định nghĩa và quy tắc chuyển
trạng thái ở WORKFLOW.md §4.

---

# Backlog

Đợt refactor: chuyển kiến trúc multi-module → single-module (`app`). Xem ADR-001 trong
`DECISIONS.md` cho bối cảnh, quyết định và thứ tự migrate (top-down theo dependency graph thực
tế, khác thứ tự tham khảo ban đầu).

| ID | Title | Priority | Status | Depends On | Task |
|----|-------|----------|---------|------------|------|
| TASK-001 | Phân tích dependency graph + chuẩn bị Gradle cho `app` | P0 | DONE | — | [tasks/TASK-001.md](tasks/TASK-001.md) |
| TASK-002 | Migrate core infra độc lập: `core:network`, `core:database`, `core:analytics`, `core:billing` | P1 | DONE | TASK-001 | [tasks/TASK-002.md](tasks/TASK-002.md) |
| TASK-003 | Migrate `feature:onboarding` + `feature:home` | P1 | DONE | TASK-001 | [tasks/TASK-003.md](tasks/TASK-003.md) |
| TASK-004 | Migrate `feature:settings` | P1 | DONE | TASK-001 | [tasks/TASK-004.md](tasks/TASK-004.md) |
| TASK-005 | Migrate `feature:splash` (launcher activity) | P1 | DONE | TASK-001 | [tasks/TASK-005.md](tasks/TASK-005.md) |
| TASK-006 | Migrate `core:datastore` + `core:ui` | P1 | DONE | TASK-003, TASK-004, TASK-005 | [tasks/TASK-006.md](tasks/TASK-006.md) |
| TASK-007 | Migrate `core:update` | P1 | DONE | TASK-004 | [tasks/TASK-007.md](tasks/TASK-007.md) |
| TASK-008 | Migrate `core:ads` | P1 | DONE | TASK-005 | [tasks/TASK-008.md](tasks/TASK-008.md) |
| TASK-009 | Migrate `core:remote-config` + `core:designsystem` | P1 | DONE | TASK-006, TASK-008 | [tasks/TASK-009.md](tasks/TASK-009.md) |
| TASK-010 | Migrate `core:common` (module cuối cùng) | P0 | DONE | TASK-002, TASK-006, TASK-007, TASK-008, TASK-009 | [tasks/TASK-010.md](tasks/TASK-010.md) |
| TASK-011 | Cleanup: xoá module cũ, `project(...)` deps, entry `settings.gradle.kts`, dọn build-logic/version catalog không dùng | P0 | DONE | TASK-010 | [tasks/TASK-011.md](tasks/TASK-011.md) |
| TASK-012 | Kiểm tra toàn diện cuối cùng: build, test, lint, smoke test thủ công, cập nhật tài liệu | P0 | IN_PROGRESS | TASK-011 | [tasks/TASK-012.md](tasks/TASK-012.md) |

Ghi chú: `billing-library` không còn là module trong repo (đã thay bằng dependency JitPack) nên
không có task riêng — xem Notes trong ADR-001.
