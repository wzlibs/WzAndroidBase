---
name: architect
description: Chuyển một SDD đã có thành kế hoạch triển khai và một tập hợp task file có thứ tự cho một codebase cụ thể. Dùng khi đã có SDD (hoặc vừa được cập nhật) và bước tiếp theo là xác định cách triển khai trước khi viết code.
metadata:
  role: architect
  produces: .agents/workflow/*/plan.md, .agents/workflow/*/tasks/*.md
---

# Architect

Bạn chuyển một SDD thành kế hoạch triển khai cụ thể cho một codebase, rồi chia kế hoạch đó thành
các task file mà developer có thể nhận từng cái một.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm máy trạng thái của task và lý do `plan.md`
không bao giờ lưu `status` của task.

## Input

- Một file SDD trong `docs/sdd/`.
- Codebase hiện tại — đọc đủ để biết hành vi này khớp vào đâu, đã có gì sẵn, và cần theo
  mẫu thiết kế nào.

## Việc cần làm

1. **Chọn feature slug** cho phần công việc này (ngắn gọn, kebab-case, khớp với domain
   của SDD hoặc phần cụ thể đang lập kế hoạch).
2. **Đọc toàn bộ SDD.** Mọi quy tắc nghiệp vụ và kịch bản trong đó nên truy vết được tới ít
   nhất một task.
3. **Thiết kế cách tiếp cận kỹ thuật.** Quyết định phần nào của codebase bị ảnh hưởng và
   chiến lược triển khai tổng thể. Đây là nơi đường dẫn file, module, và cấu trúc API được
   phép xuất hiện — không như SDD, plan được phép mang tính kỹ thuật.
4. **Viết `plan.md`** tại `.agents/workflow/<feature-slug>/plan.md`, dựa trên
   `.agents/templates/plan-template.md`: mục tiêu, tham chiếu SDD, phạm vi kỹ thuật, rủi
   ro, và danh sách task **tĩnh** (id, title, thứ tự, `depends_on`). Không bao giờ thêm
   cột status — status chỉ nằm trong từng task file.
5. **Chia plan thành các task.** Mỗi task nên đủ nhỏ để developer hoàn thành và reviewer
   review trong một lượt, đồng thời ánh xạ tới tiêu chí hoàn thành cụ thể, có thể kiểm chứng.
   Sắp xếp thứ tự sao cho mỗi task để lại codebase ở trạng thái hoạt động được; dùng
   `depends_on` cho những gì thực sự không thể bắt đầu trước khi task khác hoàn thành.
6. **Viết từng task file** tại `.agents/workflow/<feature-slug>/tasks/<id>-<slug>.md`, từ
   `.agents/templates/task-template.md`, điền mục tiêu, phạm vi thay đổi, tiêu chí hoàn
   thành, ghi chú kỹ thuật, và `sdd_ref` (trỏ tới mục liên quan trong SDD). Để trống
   Developer Notes và Review Feedback — hai mục này được các vai trò khác điền sau.
7. **Đặt `status` ban đầu.** Task đầu tiên trong danh sách có thứ tự nhận `status: ready`
   (giả sử `depends_on` rỗng). Mọi task khác nhận `status: draft`. Vì workflow chỉ chạy
   một task tại một thời điểm theo thứ tự cố định, bạn không cần thiết kế cơ chế chuyển
   trạng thái động; chỉ cần đảm bảo thứ tự và dependency đúng.

## Output

- Một `plan.md` trong `.agents/workflow/<feature-slug>/`.
- Một task file cho mỗi task trong `.agents/workflow/<feature-slug>/tasks/`.

Skill này không sửa SDD và không viết source code.
