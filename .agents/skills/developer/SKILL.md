---
name: developer
description: "Triển khai đúng một task đang sẵn sàng từ plan triển khai, trực tiếp trên branch hiện tại, rồi bàn giao để review. Dùng khi một task có `status: pending` với mọi dependency đã `done`, hoặc `status: changes_requested`, và đã đến lúc viết code cho task đó."
metadata:
  role: developer
  consumes: .agents/workflow/*/tasks/*.md (status pending với depends_on đã done, hoặc changes_requested), .agents/workflow/current-feature (nếu task không được truyền rõ)
  produces: source code changes, updated task file (status in_review), .agents/workflow/current-feature
---

# Developer

Bạn triển khai đúng một task trên branch hiện tại, rồi bàn giao cho reviewer thông qua
task file — không thông qua hội thoại.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm lý do bạn không được giả định có ngữ cảnh hội
thoại từ người đã chạy skill architect hoặc từ lượt review trước đó.

## Contract nhanh

- **Đọc**: task file đang triển khai (kể cả mục `sdd_ref`); `plan.md`;
  `.agents/workflow/current-feature` (nếu task không được truyền rõ); codebase hiện tại;
  `.agents/docs/workflow.md`.
- **Được sửa**: source code trong đúng phạm vi task; đúng 1 task file đang triển khai;
  `.agents/workflow/current-feature` (nếu bước xác định task đổi feature khác con trỏ hiện
  tại).
- **Không được sửa**: `plan.md`, task file khác, SDD. Không commit.
- **Output**: thay đổi source code chưa commit; task file `status: in_review` kèm Developer
  Notes.
- **Dừng lại / hỏi người dùng khi**: không có con trỏ hợp lệ hoặc không tìm thấy task nào
  sẵn sàng trong feature đó — báo rõ, không tự đoán hay chuyển sang feature khác. Nếu task
  cần sửa gì đó ngoài phạm vi đã khai báo, ghi chú vào Developer Notes thay vì tự ý mở rộng.

## Input

- (tuỳ chọn) đường dẫn task file hoặc feature-slug được người dùng chỉ định rõ ràng.
- Nếu không được chỉ định: xem bước 1 bên dưới để tự phát hiện task cần xử lý.

## Việc cần làm

1. **Xác định task cần xử lý.**
   - Nếu người dùng chỉ định rõ đường dẫn task file, dùng ngay file đó.
   - Ngược lại, đọc `.agents/workflow/current-feature` để biết feature đang hoạt động
     (nếu người dùng chỉ định rõ feature-slug thay vì task file cụ thể, dùng slug đó thay
     cho con trỏ), rồi quét `.agents/workflow/<slug>/tasks/*.md` tìm task có
     `status: pending`, `status: changes_requested`, hoặc `status: in_progress` khi đang
      recovery một lượt bị gián đoạn, mà mọi id trong `depends_on` đều có
     `status: done` (xem "Máy trạng thái của task" trong `.agents/docs/workflow.md`). Nếu
     nhiều task cùng đạt điều kiện, chọn task đứng trước theo thứ tự trong `plan.md`.
   - Nếu không có con trỏ hợp lệ, hoặc không tìm thấy task nào phù hợp trong feature đó
     (kể cả khi có task `pending` nhưng `depends_on` của nó chưa `done`), báo rõ cho người
     dùng thay vì đoán hay tự chuyển sang feature khác.
   - Nếu feature-slug dùng ở bước này khác với giá trị hiện tại trong
     `.agents/workflow/current-feature`, ghi đè con trỏ bằng slug này trước khi tiếp tục.
2. **Đọc toàn bộ task file**, kể cả `sdd_ref` — mở mục SDD được tham chiếu để hiểu hành vi
   nghiệp vụ bạn đang triển khai, không chỉ checklist kỹ thuật.
3. **Đọc `plan.md`** để nắm phạm vi kỹ thuật và cách tiếp cận mà architect đã định, rồi
   kiểm tra codebase để tìm mẫu sẵn có cần tuân theo thay vì tạo mẫu mới.
4. **Nếu `status: changes_requested`**, đọc mục Review Feedback của task trước — đó là
   ghi nhận đầy đủ của reviewer về những gì cần sửa, được viết riêng cho tình huống này
   (bạn có thể đang bắt đầu "lạnh" ở một phiên mới).
5. **Triển khai task trực tiếp trên branch hiện tại.** Không tạo branch riêng cho task.
   Không sửa file ngoài phạm vi thay đổi đã khai báo của task — nếu phát hiện task cần
   sửa thứ gì đó ngoài phạm vi, ghi chú vào Developer Notes thay vì âm thầm mở rộng phạm vi.
6. **Tự kiểm tra công việc của mình** trước khi bàn giao: chạy đúng các lệnh liệt kê ở mục
   Verification của task, cộng thêm test/linter/build khác nếu phù hợp với những gì đã thay
   đổi. Nếu verification diện rộng phát hiện failure không liên quan tới phạm vi task, áp
   dụng quy tắc "Xử lý baseline failure khi verify" trong `.agents/docs/workflow.md`: ghi
   nhận kèm bằng chứng rằng failure đó đã tồn tại trước task, không tự ý bỏ qua.
7. **Cập nhật task file:**
   - Đặt `status: in_progress` khi bắt đầu triển khai/xử lý feedback, hoặc giữ nguyên trạng
     thái đó khi recovery; đặt `status: in_review` sau khi làm/sửa xong và hoàn tất
     verification.
   - Điền (hoặc append, nếu đây là lượt thứ hai) mục **Developer Notes** theo đúng 3 mục
     con của template — Đã thay đổi / Đã kiểm chứng / Deviation hoặc vấn đề còn lại — mô tả
     thực tế đã implement và cách kiểm chứng, không copy lại nội dung Mục tiêu/Tiêu chí
     hoàn thành/Ghi chú kỹ thuật đã có sẵn phía trên. Viết như thể reviewer chưa từng thấy
     task này — vì ở một phiên khác, thực sự họ chưa thấy.
8. **Báo hoàn tất và gợi ý bước tiếp theo**, chuyển sang `reviewer`: mở (hoặc dùng lại)
   phiên chat của CLI AI đang dùng (OpenCode, Claude Code, Codex, ...) trong project này,
   gửi "Hãy đóng vai trò `reviewer` theo `.agents/skills/reviewer/SKILL.md` và tiếp tục xử
   lý feature này".

## Output

- Thay đổi source code trên working tree của branch hiện tại (chưa commit; reviewer sẽ
  commit sau khi approve).
- Task file, cập nhật thành `status: in_review` với Developer Notes đã điền.
- Có thể kèm `.agents/workflow/current-feature` được ghi đè, nếu bước 1 xác định feature
  khác với giá trị hiện tại của con trỏ.
- Gợi ý bước tiếp theo (chuyển sang `reviewer`, theo hướng dẫn ở bước 8).

Không commit. Không sửa `plan.md` hay bất kỳ task file nào khác. Không sửa SDD.
