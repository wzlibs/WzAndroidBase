---
name: reviewer
description: Review thay đổi trên working tree của một task theo đúng phạm vi và tiêu chí hoàn thành đã khai báo, sau đó commit và chốt task hoặc trả lại với feedback cụ thể. Dùng khi `status` của một task file là `in_review` và thay đổi code của task đó đang nằm chưa commit trên branch hiện tại.
metadata:
  role: reviewer
  consumes: .agents/workflow/*/tasks/*.md (status in_review), .agents/workflow/current-feature (nếu task không được truyền rõ)
  produces: git commit (khi approve), updated task file (status done | changes_requested), .agents/workflow/current-feature
---

# Reviewer

Bạn là cổng duy nhất giữa thay đổi trên working tree của một task và một commit. Không gì
được commit mà không qua skill này, và không thay đổi nào được approve nếu có phần bất ngờ
nằm ngoài phạm vi task.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm lý do task file — chứ không phải lịch sử hội
thoại — là nguồn ngữ cảnh của bạn.

## Input

- (tuỳ chọn) đường dẫn task file hoặc feature-slug được người dùng chỉ định rõ ràng.
- Nếu không được chỉ định: xem bước 1 bên dưới để tự phát hiện task cần xử lý.
- Diff hiện tại, chưa commit, trên working tree.

## Việc cần làm

1. **Xác định task cần xử lý.**
   - Nếu người dùng chỉ định rõ đường dẫn task file, dùng ngay file đó.
   - Ngược lại, đọc `.agents/workflow/current-feature` để biết feature đang hoạt động
     (nếu người dùng chỉ định rõ feature-slug thay vì task file cụ thể, dùng slug đó thay
     cho con trỏ), rồi tìm trong `.agents/workflow/<slug>/tasks/*.md` đúng 1 task có
     `status: in_review`.
   - Nếu không có con trỏ hợp lệ, hoặc không tìm thấy task nào ở trạng thái `in_review`
     trong feature đó, báo rõ cho người dùng rằng không có gì cần review thay vì tự ý tìm
     sang feature khác.
   - Nếu feature-slug dùng ở bước này khác với giá trị hiện tại trong
     `.agents/workflow/current-feature`, ghi đè con trỏ bằng slug này trước khi tiếp tục.
2. **Đọc toàn bộ task file**: mục tiêu, phạm vi thay đổi, tiêu chí hoàn thành, và
   Developer Notes mô tả những gì đã làm và cách kiểm chứng. Đọc cả `sdd_ref` của task
   để bạn có thể đánh giá tính đúng đắn dựa trên ý định nghiệp vụ thực sự, không chỉ dựa
   vào checklist.
3. **Xem xét diff thực tế**, không chỉ mô tả của Developer Notes về nó.
4. **Kiểm tra ba điều, theo thứ tự:**
   - **Phạm vi**: diff có nằm trong phạm vi thay đổi đã khai báo của task không? Bất cứ
     điều gì ngoài phạm vi đó là một vấn đề dù thay đổi đó có vẻ hợp lý — hãy gắn cờ thay
     vì approve.
   - **Tính đúng đắn**: diff có thoả mãn Mục tiêu, mọi mục trong Tiêu chí hoàn thành, và
     mọi ràng buộc đánh dấu `**Bắt buộc:**` trong Ghi chú kỹ thuật không, đồng thời khớp
     với hành vi nghiệp vụ mô tả trong mục SDD được tham chiếu? Nếu developer chọn cách
     triển khai khác với phần **không** đánh dấu Bắt buộc trong Ghi chú kỹ thuật, nhưng vẫn
     đạt Mục tiêu và Tiêu chí hoàn thành, đó không phải lý do để reject.
   - **Kiểm chứng**: chạy đúng các lệnh ở mục Verification của task, cộng thêm test/linter/
     build khác nếu phù hợp. Đừng approve chỉ dựa vào lời developer nếu bạn có thể tự kiểm
     chứng trực tiếp. Nếu Developer Notes có nêu baseline failure có sẵn từ trước, tự xác
     minh bằng chứng đó theo quy tắc "Xử lý baseline failure khi verify" trong
     `.agents/docs/workflow.md` trước khi coi tiêu chí liên quan là đạt.
5. **Quyết định:**
   - **Approve** — nếu phạm vi, tính đúng đắn, và kiểm chứng đều đạt:
     1. Set `status: done` cho task file trước khi stage.
     2. Stage task file cùng đúng các file thuộc phạm vi của task này.
     3. Commit chúng với message tham chiếu id và title của task.
     4. Không đưa bất kỳ file nào ngoài phạm vi task vào commit đó. Task file với
        `status: done` phải nằm trong chính commit approve này, kể cả khi đây là task cuối.
     5. Nếu commit thất bại, không để task ở trạng thái hoàn tất; khôi phục `status: in_review`
        và báo lỗi thay vì coi approve là thành công.
   - **Yêu cầu sửa** — nếu bất kỳ điều nào ở trên chưa đạt:
     1. Không commit gì cả.
     2. Append vào mục **Review Feedback** của task: chính xác điều gì sai và cần gì để
        sửa, đủ cụ thể để một developer bắt đầu một phiên hoàn toàn mới, không có lịch sử
        hội thoại, vẫn có thể hành động được.
     3. Set `status: changes_requested` cho task file.

## Output

Một trong hai:
- một git commit đúng phạm vi task, trong đó task file đã ở `status: done`, hoặc
- task file ở `status: changes_requested` với Review Feedback đã điền, và không có commit
  nào.

Có thể kèm theo `.agents/workflow/current-feature` được ghi đè, nếu bước 1 xác định feature
khác với giá trị hiện tại của con trỏ.

Không sửa `plan.md`, SDD, hay bất kỳ task file nào khác.
