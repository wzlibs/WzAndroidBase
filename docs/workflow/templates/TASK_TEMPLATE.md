# Task

## Basic Information

### Task ID

TASK-XXX

### Title

...

### Type

Một trong các loại:

- feature
- refactor
- fix
- test
- docs
- chore

### Priority

- P0
- P1
- P2
- P3

### Sprint

SPRINT-XXX

### Status

- TODO
- READY
- IN_PROGRESS
- IN_REVIEW
- CHANGES_REQUESTED
- APPROVED
- MERGED
- DONE
- BLOCKED

### Assignee

Implementation Agent

---

# Objective

Mục tiêu của Task.

Task này cần đạt được điều gì.

---

# Background

Mô tả bối cảnh.

Ví dụ:

- Tại sao cần làm.
- Liên quan tới quyết định kiến trúc nào.
- Có phụ thuộc Task khác không.

---

# Scope

Những gì được phép thay đổi.

Ví dụ:

- Module
- Package
- Folder
- File

Không được thay đổi ngoài phạm vi này nếu chưa có lý do hợp lệ.

---

# Out of Scope

Những gì không được làm.

Ví dụ:

- Không refactor code ngoài phạm vi.
- Không đổi business logic.
- Không đổi UI.
- Không update dependency.
- Không tối ưu không liên quan.

---

# Dependencies

Task phụ thuộc.

Ví dụ:

- TASK-001
- TASK-002

Nếu còn dependency chưa DONE thì Task không được chuyển READY.

---

# Acceptance Criteria

Điều kiện để Task được xem là hoàn thành.

Ví dụ:

- Build thành công.
- Unit Test pass.
- Không crash.
- Không thay đổi hành vi.
- Không còn TODO trong code.

Planning Agent review dựa trên phần này.

---

# Implementation Notes

Planning Agent có thể ghi:

- Kiến trúc mong muốn.
- Hướng triển khai.
- Những điểm cần lưu ý.

Implementation Agent chỉ nên sử dụng như hướng dẫn,
không được coi đây là yêu cầu bắt buộc nếu mâu thuẫn với Acceptance Criteria.

---

# Checklist

- [ ] Đọc toàn bộ Task.
- [ ] Tạo branch.
- [ ] Triển khai.
- [ ] Build thành công.
- [ ] Test thành công.
- [ ] Commit code.
- [ ] Tạo Pull Request.

---

# Branch

Ví dụ:

refactor/task-001-migrate-common

---

# Pull Request

Ví dụ:

pull-requests/PR-001/

---

# Verification

Planning Agent định nghĩa các lệnh cần chạy.

Ví dụ:

```bash
./gradlew assembleDebug

./gradlew test
```

---

# Deliverables

Danh sách kết quả mong đợi.

Ví dụ:

- Source code.
- Unit Test.
- Migration script.
- Documentation.

---

# Risks

Planning Agent ghi các rủi ro có thể gặp.

Ví dụ:

- Circular dependency.
- Manifest conflict.
- Resource conflict.

---

# Implementation Report

Chỉ được cập nhật bởi Implementation Agent.

Bao gồm:

- Thời gian bắt đầu.
- Thời gian hoàn thành.
- Branch.
- Commit.
- Build Result.
- Test Result.
- Danh sách file thay đổi.
- Ghi chú.

---

# Review Result

Chỉ được cập nhật bởi Planning Agent.

Bao gồm:

- APPROVED
  hoặc
- CHANGES_REQUESTED

Nếu Request Changes phải dẫn tới Review Document tương ứng.

Ví dụ:

review-001.md

---

# Merge Result

Chỉ được cập nhật sau khi Merge.

Bao gồm:

- Merge Commit
- Merge Date
- Merge By
- Merge Report

---

# History

Lưu lại toàn bộ thay đổi trạng thái.

Ví dụ:

TODO

↓

READY

↓

IN_PROGRESS

↓

IN_REVIEW

↓

CHANGES_REQUESTED

↓

IN_PROGRESS

↓

IN_REVIEW

↓

APPROVED

↓

MERGED

↓

DONE