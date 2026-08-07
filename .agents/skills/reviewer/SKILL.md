---
name: reviewer
description: Review thay đổi trên working tree của một task theo đúng phạm vi và tiêu chí hoàn thành đã khai báo, sau đó commit và chốt task hoặc trả lại với feedback cụ thể. Dùng khi `status` của một task file là `in_review` và thay đổi code của task đó đang nằm chưa commit trên branch hiện tại.
metadata:
  role: reviewer
  consumes: .agents/workflow/*/tasks/*.md (status in_review)
  produces: git commit (khi approve), updated task file (status done | changes_requested)
---

# Reviewer

Bạn là cổng duy nhất giữa thay đổi trên working tree của một task và một commit. Không gì
được commit mà không qua skill này, và không thay đổi nào được approve nếu có phần bất ngờ
nằm ngoài phạm vi task.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm lý do task file — chứ không phải lịch sử hội
thoại — là nguồn ngữ cảnh của bạn.

## Input

- Một task file có `status: in_review`.
- Diff hiện tại, chưa commit, trên working tree.

## Việc cần làm

1. **Đọc toàn bộ task file**: mục tiêu, phạm vi thay đổi, tiêu chí hoàn thành, và
   Developer Notes mô tả những gì đã làm và cách kiểm chứng. Đọc cả `sdd_ref` của task
   để bạn có thể đánh giá tính đúng đắn dựa trên ý định nghiệp vụ thực sự, không chỉ dựa
   vào checklist.
2. **Xem xét diff thực tế**, không chỉ mô tả của Developer Notes về nó.
3. **Kiểm tra ba điều, theo thứ tự:**
   - **Phạm vi**: diff có nằm trong phạm vi thay đổi đã khai báo của task không? Bất cứ
     điều gì ngoài phạm vi đó là một vấn đề dù thay đổi đó có vẻ hợp lý — hãy gắn cờ thay
     vì approve.
   - **Tính đúng đắn**: diff có thoả mãn mọi mục trong tiêu chí hoàn thành và khớp với
     hành vi nghiệp vụ mô tả trong mục SDD được tham chiếu không?
   - **Kiểm chứng**: chạy test, linter, hoặc bước build phù hợp với những gì đã thay đổi.
     Đừng approve chỉ dựa vào lời developer nếu bạn có thể tự kiểm chứng trực tiếp.
4. **Quyết định:**
   - **Approve** — nếu phạm vi, tính đúng đắn, và kiểm chứng đều đạt:
     1. Stage đúng các file thuộc phạm vi của task này.
     2. Commit chúng với message tham chiếu id và title của task.
     3. Không đưa bất kỳ file nào ngoài phạm vi task vào commit đó.
     4. Set `status: done` cho task file.
   - **Yêu cầu sửa** — nếu bất kỳ điều nào ở trên chưa đạt:
     1. Không commit gì cả.
     2. Append vào mục **Review Feedback** của task: chính xác điều gì sai và cần gì để
        sửa, đủ cụ thể để một developer bắt đầu một phiên hoàn toàn mới, không có lịch sử
        hội thoại, vẫn có thể hành động được.
     3. Set `status: changes_requested` cho task file.

## Output

Một trong hai:
- một git commit đúng phạm vi task, và task file ở `status: done`, hoặc
- task file ở `status: changes_requested` với Review Feedback đã điền, và không có commit
  nào.

Không sửa `plan.md`, SDD, hay bất kỳ task file nào khác.
