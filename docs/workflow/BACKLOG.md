# Project Backlog

## Purpose

Backlog là danh sách toàn bộ công việc của dự án.

Backlog chỉ quản lý:

- Task ID
- Tiêu đề
- Mức độ ưu tiên
- Trạng thái
- Sprint
- Phụ thuộc
- Liên kết tới Task

Backlog không chứa mô tả chi tiết của Task.

Mỗi Task phải có một file riêng trong:

docs/workflow/tasks/

---

# Rules

Planning Agent chịu trách nhiệm:

- Tạo Task mới.
- Thay đổi độ ưu tiên.
- Thay đổi Sprint.
- Đóng Task.
- Đánh dấu DONE.
- Đánh dấu BLOCKED.
- Xóa Task chưa triển khai nếu cần.

Implementation Agent:

- Chỉ được đọc.
- Không được thay đổi Backlog.

---

# Priority

Các mức ưu tiên:

P0

Khẩn cấp.
Phải hoàn thành trước.

P1

Quan trọng.

P2

Bình thường.

P3

Có thể thực hiện sau.

---

# Status

Một Task chỉ có một trạng thái.

TODO

Đã tạo nhưng chưa sẵn sàng.

READY

Sẵn sàng triển khai.

IN_PROGRESS

Đang triển khai.

IN_REVIEW

Đang review.

CHANGES_REQUESTED

Đang sửa theo review.

APPROVED

Đã được approve.

MERGED

Đã merge.

DONE

Hoàn thành.

BLOCKED

Bị chặn.

---

# Backlog

Đợt refactor: chuyển kiến trúc multi-module → single-module (`app`). Xem ADR-001 trong
`DECISIONS.md` cho bối cảnh, quyết định và thứ tự migrate (top-down theo dependency graph thực
tế, khác thứ tự tham khảo ban đầu).

| ID | Title | Priority | Sprint | Status | Depends On | Task |
|----|-------|----------|---------|---------|------------|------|
| TASK-001 | Phân tích dependency graph + chuẩn bị Gradle cho `app` | P0 | SPRINT-001 | DONE | — | [tasks/TASK-001.md](tasks/TASK-001.md) |
| TASK-002 | Migrate core infra độc lập: `core:network`, `core:database`, `core:analytics`, `core:billing` | P1 | SPRINT-002 | DONE | TASK-001 | [tasks/TASK-002.md](tasks/TASK-002.md) |
| TASK-003 | Migrate `feature:onboarding` + `feature:home` | P1 | SPRINT-003 | DONE | TASK-001 | [tasks/TASK-003.md](tasks/TASK-003.md) |
| TASK-004 | Migrate `feature:settings` | P1 | SPRINT-004 | READY | TASK-001 | [tasks/TASK-004.md](tasks/TASK-004.md) |
| TASK-005 | Migrate `feature:splash` (launcher activity) | P1 | SPRINT-002 | TODO | TASK-001 | [tasks/TASK-005.md](tasks/TASK-005.md) |
| TASK-006 | Migrate `core:datastore` + `core:ui` | P1 | SPRINT-003 | TODO | TASK-003, TASK-004, TASK-005 | [tasks/TASK-006.md](tasks/TASK-006.md) |
| TASK-007 | Migrate `core:update` | P1 | SPRINT-003 | TODO | TASK-004 | [tasks/TASK-007.md](tasks/TASK-007.md) |
| TASK-008 | Migrate `core:ads` | P1 | SPRINT-003 | TODO | TASK-005 | [tasks/TASK-008.md](tasks/TASK-008.md) |
| TASK-009 | Migrate `core:remote-config` + `core:designsystem` | P1 | SPRINT-004 | TODO | TASK-006, TASK-008 | [tasks/TASK-009.md](tasks/TASK-009.md) |
| TASK-010 | Migrate `core:common` (module cuối cùng) | P0 | SPRINT-004 | TODO | TASK-002, TASK-006, TASK-007, TASK-008, TASK-009 | [tasks/TASK-010.md](tasks/TASK-010.md) |
| TASK-011 | Cleanup: xoá module cũ, `project(...)` deps, entry `settings.gradle.kts`, dọn build-logic/version catalog không dùng | P0 | SPRINT-005 | TODO | TASK-010 | [tasks/TASK-011.md](tasks/TASK-011.md) |
| TASK-012 | Kiểm tra toàn diện cuối cùng: build, test, lint, smoke test thủ công, cập nhật tài liệu | P0 | SPRINT-005 | TODO | TASK-011 | [tasks/TASK-012.md](tasks/TASK-012.md) |

Ghi chú: `billing-library` không còn là module trong repo (đã thay bằng dependency JitPack) nên
không có task riêng — xem Notes trong ADR-001. Sprint SPRINT-002 trở đi sẽ được Planning Agent mở
chính thức sau khi Sprint hiện tại (SPRINT-001) DONE; nhãn Sprint ở trên chỉ mang tính lộ trình
tham khảo.

---

# Notes

Quy tắc:

- Chỉ có một Task ở trạng thái READY trong cùng một thời điểm, trừ khi Planning Agent chủ động mở nhiều Task độc lập.
- Một Task chỉ được chuyển sang READY khi các Task phụ thuộc đã ở trạng thái DONE.
- Không được xóa lịch sử Task đã DONE.
- Task phải có file tương ứng trong thư mục `tasks/`.