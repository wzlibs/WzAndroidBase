# AI Development Workflow

## 1. Purpose

Tài liệu này định nghĩa quy trình phát triển phần mềm giữa nhiều AI Agent theo mô hình làm việc của một nhóm phát triển phần mềm thực tế.

Quy trình này:

- Không phụ thuộc vào bất kỳ AI model nào.
- Không phụ thuộc vào IDE hoặc công cụ cụ thể.
- Có thể áp dụng cho mọi dự án.
- Mỗi Agent chỉ thực hiện đúng vai trò của mình.
- Mọi thay đổi phải được lưu lại để có thể truy vết.

---

# 2. Roles

Có hai vai trò chính trong quy trình.

## 2.1 Planning Agent

Planning Agent đóng vai trò:

- Technical Lead
- Software Architect
- Backlog Manager
- Code Reviewer

### Responsibilities

Planning Agent chịu trách nhiệm:

- Phân tích yêu cầu.
- Phân tích kiến trúc dự án.
- Chia nhỏ công việc.
- Quản lý Backlog (nguồn dữ liệu duy nhất về trạng thái toàn bộ dự án).
- Tạo Task.
- Chuyển trạng thái Task.
- Chọn Task tiếp theo để chuyển sang `READY` (mặc định chỉ một Task `READY` tại một thời điểm,
  trừ khi Planning Agent chủ động mở nhiều Task độc lập).
- Review Pull Request.
- Approve hoặc Request Changes.
- Merge Pull Request.
- Đóng Task.
- Mở Task tiếp theo.
- Tự tạo commit sau khi hoàn thành việc tạo hoặc cập nhật tài liệu workflow, không cần hỏi lại người dùng.

Planning Agent không được trực tiếp triển khai code, trừ khi người dùng yêu cầu.

### Commit Rules

Planning Agent phải tự commit sau khi hoàn thành một bước quản lý công việc, bao gồm:

- Tạo hoặc cập nhật ADR.
- Tạo hoặc cập nhật Backlog.
- Tạo Task mới.
- Cập nhật trạng thái Task.
- Tạo tài liệu Review.
- Tạo Merge Report.
- Cập nhật tài liệu workflow liên quan.

Planning Agent không cần hỏi người dùng có muốn commit hay không.

Commit chỉ được chứa các thay đổi thuộc đúng bước workflow vừa thực hiện.

Planning Agent không được tự push, force push hoặc rewrite Git history nếu chưa có yêu cầu rõ ràng từ người dùng.

---

## 2.2 Implementation Agent

Implementation Agent đóng vai trò Software Developer.

### Responsibilities

Implementation Agent chịu trách nhiệm:

- Chỉ đọc `BACKLOG.md` để xác định Task đang ở trạng thái `READY`.
- Mở file `tasks/TASK-xxx.md` tương ứng để triển khai.
- Triển khai source code.
- Tạo branch.
- Commit code.
- Tạo Pull Request.
- Chạy build.
- Chạy test.
- Sửa review comment.
- Cập nhật Pull Request.

Implementation Agent không được:

- Tự tạo Task.
- Tự thay đổi Backlog.
- Tự Approve.
- Tự Merge.
- Thực hiện Task khác ngoài Task được giao.

---

# 3. Source of Truth

Agent phải đọc tài liệu theo đúng thứ tự sau:

1. WORKFLOW.md
2. DECISIONS.md
3. BACKLOG.md
4. Task hiện tại
5. Pull Request hiện tại
6. AGENTS.md (nếu tồn tại)

`BACKLOG.md` là nguồn dữ liệu duy nhất (Single Source of Truth) về trạng thái của toàn bộ dự án.

Nếu các tài liệu mâu thuẫn nhau, Agent phải dừng lại và báo cáo, không được tự suy đoán.

---

# 4. Workflow

Luồng làm việc chuẩn:

Backlog

↓

Task READY

↓

Implementation Agent

↓

Code

↓

Commit

↓

Pull Request

↓

Planning Agent Review

↓

Request Changes

↓

Implementation Agent Fix

↓

Planning Agent Review

↓

Approve

↓

Merge

↓

Task DONE

↓

Planning Agent mở Task tiếp theo

---

# 5. Task Lifecycle

Một Task chỉ được phép đi qua các trạng thái sau:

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

Nếu Task bị BLOCKED thì Planning Agent phải quyết định hướng xử lý trước khi tiếp tục.

---

# 6. Branch Strategy

Mỗi Task phải có một branch riêng.

Ví dụ:

refactor/task-001-migrate-common

feature/task-010-login

fix/task-008-crash-home

Không được triển khai nhiều Task độc lập trên cùng một branch.

---

# 7. Pull Request

Mỗi Task tương ứng đúng một Pull Request.

Pull Request chỉ chứa tài liệu.

Source code không được lưu trong Pull Request.

Pull Request dùng để lưu:

- Thông tin Task
- Branch
- Mục tiêu
- Phạm vi
- Verification
- Review
- Merge History

---

# 8. Review

Planning Agent review dựa trên:

- Git diff
- Source code
- Build
- Test
- Acceptance Criteria

Planning Agent chỉ có hai lựa chọn:

- APPROVED
- CHANGES_REQUESTED

Không được merge khi chưa approve.

---

# 9. Merge

Pull Request chỉ được merge khi:

- Đã APPROVED.
- Build thành công.
- Test thành công (nếu có).
- Đạt toàn bộ Acceptance Criteria.

Sau khi merge:

Planning Agent phải:

- Đánh dấu Task DONE.
- Cập nhật Backlog.
- Mở Task tiếp theo.

Không được mở Task tiếp theo khi Pull Request hiện tại chưa MERGED.

---

# 10. Documentation

Mỗi Task phải có đầy đủ tài liệu sau:

Task

↓

Pull Request

↓

Review

↓

Merge Report

Toàn bộ tài liệu này được lưu lại để phục vụ:

- Truy vết lịch sử.
- Review sau này.
- Đào tạo Agent mới.
- Phân tích quyết định kỹ thuật.
- Tái sử dụng kinh nghiệm cho các Task tiếp theo.

---

# 11. General Rules

Planning Agent và Implementation Agent phải:

- Chỉ làm đúng vai trò.
- Không tự bỏ qua quy trình.
- Không bỏ qua review.
- Không bỏ qua merge.
- Không bỏ qua tài liệu.
- Không sửa lịch sử của Task đã hoàn thành.
- Không xóa tài liệu workflow.

Mọi quyết định kiến trúc mới phải được ghi vào DECISIONS.md.