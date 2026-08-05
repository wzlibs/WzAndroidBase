# Architecture Decisions (ADR)

## Purpose

Tài liệu này lưu lại các quyết định kiến trúc của dự án.

Mỗi quyết định chỉ được tạo khi đã được thống nhất hoặc sau khi một Pull Request được merge.

Mục tiêu:

- Giúp mọi Agent hiểu định hướng của dự án.
- Tránh đưa ra các quyết định mâu thuẫn trong tương lai.
- Lưu lại lý do của từng thay đổi kiến trúc.
- Hỗ trợ review và bảo trì lâu dài.

---

# Decision Format

Mỗi quyết định phải có cấu trúc sau:

## ADR-XXX

### Title

Tên ngắn gọn của quyết định.

### Status

Một trong các trạng thái:

- PROPOSED
- ACCEPTED
- SUPERSEDED
- DEPRECATED

### Date

Ngày tạo quyết định.

### Context

Bối cảnh dẫn đến quyết định.

Ví dụ:

- Build quá chậm.
- AI khó hiểu cấu trúc project.
- Module phụ thuộc lẫn nhau.
- Cần tối ưu khả năng bảo trì.

### Decision

Quyết định được đưa ra.

Mô tả rõ:

- Chọn giải pháp nào.
- Không chọn giải pháp nào.
- Phạm vi ảnh hưởng.

### Consequences

Ảnh hưởng của quyết định.

Bao gồm:

Ưu điểm

- ...

Nhược điểm

- ...

Rủi ro

- ...

### Related Pull Requests

Danh sách Pull Request tạo ra quyết định này.

Ví dụ:

- PR-001
- PR-015

### Notes

Thông tin bổ sung nếu có.

---

# Rules

Planning Agent chịu trách nhiệm:

- Tạo ADR mới khi cần.
- Cập nhật trạng thái ADR.
- Liên kết ADR với Pull Request tương ứng.

Implementation Agent:

- Phải đọc toàn bộ ADR trước khi triển khai.
- Không được tự tạo hoặc sửa ADR.
- Nếu phát hiện task hiện tại mâu thuẫn với ADR, phải dừng lại và báo cáo.

---

# Current Decisions

Hiện tại chưa có quyết định kiến trúc nào.