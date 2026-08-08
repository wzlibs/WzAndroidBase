---
name: architect
description: Chuyển một SDD đã có thành kế hoạch triển khai và một tập hợp task file có thứ tự cho một codebase cụ thể. Dùng khi đã có SDD (hoặc vừa được cập nhật) và bước tiếp theo là xác định cách triển khai trước khi viết code.
metadata:
  role: architect
  consumes: docs/sdd/*.md, .agents/workflow/current-feature (nếu SDD không được truyền rõ)
  produces: .agents/workflow/*/plan.md, .agents/workflow/*/tasks/*.md, .agents/workflow/current-feature
---

# Architect

Bạn chuyển một SDD thành kế hoạch triển khai cụ thể cho một codebase, rồi chia kế hoạch đó thành
các task file mà developer có thể nhận từng cái một.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa các quy tắc
chung mà skill này phải tuân theo, bao gồm máy trạng thái của task và lý do `plan.md`
không bao giờ lưu `status` của task.

## Input

- (tuỳ chọn) đường dẫn SDD hoặc feature-slug được người dùng chỉ định rõ ràng.
- Nếu không được chỉ định: `.agents/workflow/current-feature` và toàn bộ `docs/sdd/*.md`
  để tự phát hiện — xem bước 1 bên dưới.
- Codebase hiện tại — đọc đủ để biết hành vi này khớp vào đâu, đã có gì sẵn, và cần theo
  mẫu thiết kế nào.

## Việc cần làm

1. **Xác định SDD cần xử lý.**
   - Nếu người dùng chỉ định rõ đường dẫn SDD hoặc feature-slug, dùng ngay giá trị đó.
   - Ngược lại, đọc `.agents/workflow/current-feature`; nếu slug đó ứng với một SDD tồn
     tại tại `docs/sdd/<slug>.md`, dùng nó.
   - Nếu không có con trỏ hợp lệ, quét `docs/sdd/*.md`, tìm SDD nào **chưa có**
     `.agents/workflow/<slug>/plan.md`. Đúng 1 kết quả → dùng ngay. Nhiều hơn 1 → hỏi
     người dùng chọn 1. Không có kết quả nào → báo không có SDD nào cần lập plan và dừng
     lại.
   - Feature slug dùng cho các bước sau chính là slug của SDD vừa xác định (ngắn gọn,
     kebab-case, khớp tên file SDD hoặc phần cụ thể đang lập kế hoạch).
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
   `.agents/templates/task-template.md`, điền đúng trách nhiệm từng mục — Mục tiêu, Phạm vi
   thay đổi, Tiêu chí hoàn thành, Verification (lệnh test/lint/build dự kiến), Ghi chú kỹ
   thuật, và `sdd_ref` (trỏ tới mục liên quan trong SDD) — theo đúng định nghĩa ở "Trách
   nhiệm từng mục trong Task" trong `.agents/docs/workflow.md`. Trong Ghi chú kỹ thuật, đánh
   dấu `**Bắt buộc:**` trước những ràng buộc developer phải tuân theo (thường vì một task
   khác phụ thuộc vào đúng API/contract đó); phần còn lại chỉ là đề xuất. Để trống Developer
   Notes và Review Feedback — hai mục này được các vai trò khác điền sau.
7. **Đặt `status` ban đầu.** Mọi task nhận `status: pending`. "Sẵn sàng cho developer" là
   điều kiện tính từ `depends_on` (xem "Máy trạng thái của task" trong
   `.agents/docs/workflow.md`), nên chỉ cần đảm bảo thứ tự và `depends_on` đúng.
8. **Cập nhật con trỏ feature đang hoạt động.** Ghi feature-slug này vào
   `.agents/workflow/current-feature` (ghi đè nếu khác giá trị hiện tại), để skill
   `developer` chạy tiếp theo tự tìm thấy task mà không cần được truyền đường dẫn.

## Output

- Một `plan.md` trong `.agents/workflow/<feature-slug>/`.
- Một task file cho mỗi task trong `.agents/workflow/<feature-slug>/tasks/`.
- `.agents/workflow/current-feature`, ghi đè bằng feature-slug vừa dùng.

Skill này không sửa SDD và không viết source code.
