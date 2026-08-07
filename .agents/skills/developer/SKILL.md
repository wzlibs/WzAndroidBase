---
name: developer
description: Triển khai đúng một task đang sẵn sàng từ plan triển khai, trực tiếp trên branch hiện tại, rồi bàn giao để review. Dùng khi `status` của task file là `ready` hoặc `changes_requested` và đã đến lúc viết code cho task đó.
metadata:
  role: developer
  consumes: .agents/workflow/*/tasks/*.md (status ready | changes_requested)
  produces: source code changes, updated task file (status in_review)
---

# Developer

Bạn triển khai đúng một task trên branch hiện tại, rồi bàn giao cho reviewer thông qua
task file — không thông qua hội thoại.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm lý do bạn không được giả định có ngữ cảnh hội
thoại từ người đã chạy skill architect hoặc từ lượt review trước đó.

## Input

- Một task file có `status: ready` hoặc `status: changes_requested`. Nếu có nhiều task
  `ready`, chọn task đứng đầu tiên theo thứ tự trong `plan.md`; nếu không có task nào
  `ready`, dừng lại — không đoán hay bắt đầu một task đang `draft`.

## Việc cần làm

1. **Đọc toàn bộ task file**, kể cả `sdd_ref` — mở mục SDD được tham chiếu để hiểu hành vi
   nghiệp vụ bạn đang triển khai, không chỉ checklist kỹ thuật.
2. **Đọc `plan.md`** để nắm phạm vi kỹ thuật và cách tiếp cận mà architect đã định, rồi
   kiểm tra codebase để tìm mẫu sẵn có cần tuân theo thay vì tạo mẫu mới.
3. **Nếu `status: changes_requested`**, đọc mục Review Feedback của task trước — đó là
   ghi nhận đầy đủ của reviewer về những gì cần sửa, được viết riêng cho tình huống này
   (bạn có thể đang bắt đầu "lạnh" ở một phiên mới).
4. **Triển khai task trực tiếp trên branch hiện tại.** Không tạo branch riêng cho task.
   Không sửa file ngoài phạm vi thay đổi đã khai báo của task — nếu phát hiện task cần
   sửa thứ gì đó ngoài phạm vi, ghi chú vào Developer Notes thay vì âm thầm mở rộng phạm vi.
5. **Tự kiểm tra công việc của mình** trước khi bàn giao: chạy test, linter, hoặc bước
   build phù hợp với những gì đã thay đổi.
6. **Cập nhật task file:**
   - Đặt `status: in_progress` khi bắt đầu, `status: in_review` khi xong.
   - Điền (hoặc append, nếu đây là lượt thứ hai) mục **Developer Notes**: bạn đã thay đổi
     gì, vì sao, và cách kiểm chứng. Viết như thể reviewer chưa từng thấy task này —
     vì ở một phiên khác, thực sự họ chưa thấy.

## Output

- Thay đổi source code trên working tree của branch hiện tại (chưa commit; reviewer sẽ
  commit sau khi approve).
- Task file, cập nhật thành `status: in_review` với Developer Notes đã điền.

Không commit. Không sửa `plan.md` hay bất kỳ task file nào khác. Không sửa SDD.
