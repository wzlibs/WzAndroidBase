# Current Sprint

## Purpose

Sprint là tập hợp các Task sẽ được thực hiện trong một giai đoạn.

Planning Agent chịu trách nhiệm:

- Tạo Sprint.
- Chọn Task từ Backlog.
- Sắp xếp thứ tự triển khai.
- Quản lý tiến độ Sprint.
- Đóng Sprint.

Implementation Agent:

- Chỉ được đọc.
- Không được chỉnh sửa Sprint.

---

# Sprint Information

## Sprint ID

SPRINT-001

## Name

Multi-module → Single-module: Phân tích & chuẩn bị `app`

## Goal

- Xác nhận dependency graph thực tế giữa 17 module Gradle và thứ tự migrate an toàn (không gây
  duplicate-class conflict) — đã hoàn thành, ghi tại ADR-001 (`DECISIONS.md`) và TASK-001.
- Chuẩn bị cấu hình Gradle của `app` (thêm convention plugin còn thiếu: `wz.android.room`,
  `wz.kotlin.serialization`) để sẵn sàng nhận source từ các module khác ở các sprint sau —
  **không di chuyển source code trong sprint này**.
- Đảm bảo project vẫn build/test thành công, không thay đổi hành vi ứng dụng.

## Status

Một trong các trạng thái:

PLANNING

ACTIVE

BLOCKED

COMPLETED

Hiện tại:

PLANNING

---

# Current Task

Task hiện tại được phép triển khai.

Task ID

TASK-001

Status

READY

Owner

Implementation Agent

Branch

None (chưa tạo — tạo khi Task chuyển IN_PROGRESS)

Pull Request

None

---

# Sprint Tasks

| Order | Task | Status | Priority |
|------:|------|---------|----------|
| 1 | TASK-001 — Phân tích dependency graph + chuẩn bị Gradle cho `app` | READY | P0 |

---

# Sprint Progress

## Total Tasks

1

## Completed

0

## Remaining

1

---

# Blocking Issues

Nếu Sprint đang bị chặn, Planning Agent phải ghi rõ nguyên nhân.

Ví dụ:

- Chưa có API.
- Chưa thống nhất kiến trúc.
- Build đang lỗi.
- Đang chờ review.

Hiện tại:

None

---

# Sprint Notes

- Sprint này chủ đích **chỉ chứa TASK-001** (chuẩn bị, không migrate source) để giữ đúng nguyên
  tắc "chỉ task đầu tiên đủ điều kiện READY" và cho phép review độc lập trước khi mở rộng phạm vi.
- Sau khi TASK-001 DONE, Planning Agent sẽ mở SPRINT-002 gồm các task migrate "wave 1"
  (TASK-002, TASK-003, TASK-004, TASK-005 — các module chỉ còn `app` phụ thuộc trực tiếp hoặc chỉ
  còn `app` + 1 module cùng wave phụ thuộc), theo đúng roadmap trong `BACKLOG.md`.
- Rủi ro kỹ thuật xuyên suốt toàn bộ đợt refactor (áp dụng từ SPRINT-002 trở đi, đã ghi chi tiết
  trong TASK-001 và ADR-001): mọi file dùng `R.xxx`/`*Binding` không qualify sẽ cần thêm import
  tường minh (`com.wz.base.R`, `com.wz.base.databinding.XxxBinding`) sau khi module merge vào
  `app`, vì R-class/ViewBinding-class theo namespace riêng của từng module hiện tại sẽ không còn.
- Blocker cần người dùng xác nhận (không tự suy đoán theo WORKFLOW.md §3): `docs/refactor/
  REFACTOR-INSTRUCTIONS.md` trỏ tới một bộ tài liệu/quy trình migrate khác (`docs/refactor/*`)
  chưa tồn tại đầy đủ, xung đột tiềm ẩn với `docs/workflow/`. Xem Notes trong ADR-001.

---

# Completion Rules

Sprint chỉ được đánh dấu COMPLETED khi:

- Không còn Task ở trạng thái:
    - READY
    - IN_PROGRESS
    - IN_REVIEW
    - CHANGES_REQUESTED
    - APPROVED

- Tất cả Task trong Sprint đã ở trạng thái:
    - DONE
      hoặc
    - CANCELLED

Sau khi Sprint hoàn thành:

Planning Agent:

- Đóng Sprint.
- Tạo Sprint mới nếu còn Backlog.
- Chọn Task tiếp theo từ Backlog.

Implementation Agent không được tự tạo Sprint mới.