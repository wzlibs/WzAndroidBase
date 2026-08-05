# Merge Report

## Purpose

Tài liệu này ghi lại kết quả cuối cùng của Pull Request sau khi được merge.

Planning Agent là người duy nhất được cập nhật tài liệu này.

Implementation Agent chỉ được đọc.

Mỗi Pull Request chỉ có duy nhất một Merge Report.

---

# Merge Information

## Pull Request

PR-XXX

## Task

TASK-XXX

## Source Branch

...

## Target Branch

...

## Merge Commit

...

## Merged By

Planning Agent

## Merge Date

YYYY-MM-DD HH:mm:ss

---

# Merge Result

## Status

MERGED

---

## Verification Summary

Planning Agent xác nhận:

- Build thành công.
- Test thành công.
- Review hoàn tất.
- Acceptance Criteria đạt.
- Không còn Review Item ở trạng thái Open.

---

# Deliverables

Danh sách những gì đã hoàn thành.

Ví dụ:

- Source code
- Unit Test
- Documentation
- Migration Script
- Resource
- Configuration

---

# Files Impacted

Các thư mục hoặc module chính bị ảnh hưởng.

Ví dụ:

- app/
- core/common/
- docs/

Không cần liệt kê toàn bộ Git diff.

---

# Architecture Impact

Có thay đổi kiến trúc hay không.

Nếu có:

- Mô tả ngắn.
- Liên kết ADR tương ứng.

Ví dụ:

ADR-003

---

# Risks After Merge

Nếu sau khi merge vẫn còn rủi ro cần theo dõi.

Ví dụ:

- Cần monitor Crashlytics.
- Chưa có dữ liệu production.
- Chưa benchmark performance.

Nếu không có:

None

---

# Follow-up Tasks

Nếu việc merge tạo ra các công việc tiếp theo.

Ví dụ:

TASK-010

TASK-011

Nếu không có:

None

---

# Lessons Learned

Những kinh nghiệm rút ra từ Task.

Ví dụ:

- Không migrate Resource trước Manifest.
- Luôn build sau mỗi module.
- Không merge khi còn TODO.
- Tách commit nhỏ giúp review nhanh hơn.

Planning Agent nên bổ sung nội dung này để các Agent sau có thể học lại.

---

# Notes

Thông tin bổ sung nếu có.