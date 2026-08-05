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

Initial Project Setup

## Goal

Mục tiêu của Sprint.

Ví dụ:

- Chuyển toàn bộ module common vào app.
- Đảm bảo project vẫn build thành công.
- Không thay đổi hành vi ứng dụng.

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

None

Status

None

Owner

Implementation Agent

Branch

None

Pull Request

None

---

# Sprint Tasks

| Order | Task | Status | Priority |
|------:|------|---------|----------|

Chưa có Task.

---

# Sprint Progress

## Total Tasks

0

## Completed

0

## Remaining

0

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

Planning Agent có thể ghi:

- Mục tiêu Sprint.
- Các lưu ý triển khai.
- Rủi ro.
- Những điểm cần theo dõi.

Hiện chưa có ghi chú.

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