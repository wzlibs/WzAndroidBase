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

SPRINT-002

## Name

Multi-module → Single-module: Wave 1 — migrate core infra độc lập

## Goal

- Migrate `core:network`, `core:database`, `core:analytics`, `core:billing` (Wave 1, chỉ `app`
  phụ thuộc trực tiếp) vào `app`, giữ nguyên hành vi (TASK-002).
- Giữ kỷ luật "một Task READY tại một thời điểm": TASK-003/004/005 (cũng thuộc Wave 1, độc lập
  với TASK-002) chưa mở READY trong Sprint này — sẽ mở tuần tự sau khi TASK-002 DONE, trừ khi
  người dùng yêu cầu mở song song nhiều Task độc lập.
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

TASK-002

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
| 1 | TASK-002 — Migrate core infra độc lập (`core:network`, `core:database`, `core:analytics`, `core:billing`) | READY | P1 |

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

- **SPRINT-001 (COMPLETED 2026-08-05):** TASK-001 (chuẩn bị Gradle `app`) — DONE, merge commit
  `c39d553`, PR-001 APPROVED/MERGED. Không có Task nào khác trong SPRINT-001.
- Sprint này (SPRINT-002) mở đúng 1 Task (TASK-002) theo nguyên tắc "chỉ một Task READY tại một
  thời điểm" ở BACKLOG.md, dù TASK-003/004/005 cũng đã đủ điều kiện (chỉ phụ thuộc TASK-001, nay
  đã DONE). Có thể mở thêm nếu người dùng muốn triển khai song song nhiều Task độc lập.
- Rủi ro kỹ thuật xuyên suốt toàn bộ đợt refactor từ Sprint này trở đi (ghi chi tiết trong
  TASK-001 và ADR-001): mọi file dùng `R.xxx`/`*Binding` không qualify sẽ cần thêm import tường
  minh (`com.wz.base.R`, `com.wz.base.databinding.XxxBinding`) sau khi module merge vào `app`.
  TASK-002 không bị ảnh hưởng (4 module không có resource XML).
- Blocker cần người dùng xác nhận (không tự suy đoán theo WORKFLOW.md §3): `docs/refactor/
  REFACTOR-INSTRUCTIONS.md` trỏ tới một bộ tài liệu/quy trình migrate khác (`docs/refactor/*`)
  chưa tồn tại đầy đủ, xung đột tiềm ẩn với `docs/workflow/`. Xem Notes trong ADR-001. Vẫn chưa có
  phản hồi — giữ nguyên `docs/workflow/` làm nguồn chân lý.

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