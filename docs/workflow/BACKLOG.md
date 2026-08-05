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

| ID | Title | Priority | Sprint | Status | Depends On | Task |
|----|-------|----------|---------|---------|------------|------|

Hiện chưa có Task nào.

---

# Notes

Quy tắc:

- Chỉ có một Task ở trạng thái READY trong cùng một thời điểm, trừ khi Planning Agent chủ động mở nhiều Task độc lập.
- Một Task chỉ được chuyển sang READY khi các Task phụ thuộc đã ở trạng thái DONE.
- Không được xóa lịch sử Task đã DONE.
- Task phải có file tương ứng trong thư mục `tasks/`.