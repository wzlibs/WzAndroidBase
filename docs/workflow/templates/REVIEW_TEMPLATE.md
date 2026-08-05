# Pull Request Review

## Purpose

Tài liệu này lưu toàn bộ lịch sử review của Pull Request.

Planning Agent là người duy nhất được cập nhật tài liệu này.

Implementation Agent chỉ được đọc.

Mỗi lần review sẽ thêm một phiên review mới vào cuối tài liệu.

Không được sửa hoặc xóa lịch sử review trước đó.

---

# Review History

---

## Review #1

### Date

YYYY-MM-DD HH:mm:ss

### Reviewer

Planning Agent

### Pull Request

PR-XXX

### Result

Một trong hai trạng thái:

- APPROVED
- CHANGES_REQUESTED

### Summary

Tóm tắt kết quả review.

Ví dụ:

- Build thành công.
- Code đúng kiến trúc.
- Còn thiếu Unit Test.

### Review Items

| ID | Severity | File | Description | Resolution |
|----|----------|------|-------------|------------|

Severity:

- Critical
- Major
- Minor
- Suggestion

Resolution:

- Open
- Fixed
- Accepted
- Rejected

Nếu không có lỗi:

None

### General Comments

Các nhận xét tổng quát.

Ví dụ:

- Cấu trúc package hợp lý.
- Có thể tách hàm nhỏ hơn.
- Naming cần thống nhất.

### Required Actions

Những việc Implementation Agent phải thực hiện.

Ví dụ:

- Thêm Unit Test.
- Đổi tên package.
- Xóa dead code.

Nếu APPROVED:

None

### Verification

Planning Agent ghi các bước đã kiểm tra.

Ví dụ:

- Build
- Unit Test
- Manual Test
- Architecture
- Dependency
- Resource
- Manifest

### Conclusion

Nếu:

CHANGES_REQUESTED

Planning Agent phải dừng tại đây và chờ Implementation Agent cập nhật Pull Request.

Nếu:

APPROVED

Planning Agent có thể tiếp tục thực hiện Merge.

---

## Review #2

...

---

## Review #3

...

---

# Review Summary

## Total Reviews

0

## Request Changes

0

## Approved

0

## Final Result

Một trong:

- APPROVED
- MERGED