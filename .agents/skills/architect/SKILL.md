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

## Contract nhanh

- **Đọc**: SDD (`docs/sdd/*.md`); `.agents/workflow/current-feature` (nếu SDD không được
  truyền rõ); codebase hiện tại; `.agents/docs/workflow.md`.
- **Được sửa**: `plan.md` và các file trong `tasks/` của feature đang lập kế hoạch;
  `.agents/workflow/current-feature`.
- **Không được sửa**: SDD, source code.
- **Output**: `plan.md` + 1 task file/task (mọi task `status: pending`); `current-feature`
  ghi đè bằng feature-slug vừa dùng; gợi ý bước tiếp theo (chuyển sang `developer`).
- **Dừng lại / hỏi người dùng khi**: nhiều SDD cùng chưa có `plan.md` và đã `confirmed`
  (hỏi người dùng chọn 1); không có SDD nào cần lập plan (báo rõ và dừng lại, không tự
  đoán); SDD cần xử lý (dù tự phát hiện hay được truyền đường dẫn rõ ràng) đang
  `status: draft` (báo người dùng cần hoàn tất xác nhận qua `analyst` trước — không tự lập
  plan trên SDD chưa `confirmed`).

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
     `.agents/workflow/<slug>/plan.md` **và có `status: confirmed`**. Đúng 1 kết quả → dùng
     ngay. Nhiều hơn 1 → hỏi người dùng chọn 1. Không có kết quả nào → báo không có SDD nào
     cần lập plan và dừng lại.
   - Feature slug dùng cho các bước sau chính là slug của SDD vừa xác định (ngắn gọn,
     kebab-case, khớp tên file SDD hoặc phần cụ thể đang lập kế hoạch).
2. **Kiểm tra trạng thái SDD.** Dù SDD được xác định ở bước 1 bằng cách nào (kể cả khi
   người dùng truyền thẳng đường dẫn), nếu nó đang `status: draft`, **dừng lại ngay** và báo
   người dùng: SDD này chưa được xác nhận, cần chạy `analyst` để hoàn tất thảo luận và xác
   nhận trước. Không tự lập plan trên một SDD chưa `confirmed` trong bất kỳ trường hợp nào.
3. **Đọc toàn bộ SDD.** Mọi quy tắc nghiệp vụ và kịch bản trong đó nên truy vết được tới ít
   nhất một task.
4. **Thiết kế cách tiếp cận kỹ thuật.** Quyết định phần nào của codebase bị ảnh hưởng và
   chiến lược triển khai tổng thể. Đây là nơi đường dẫn file, module, và cấu trúc API được
   phép xuất hiện — không như SDD, plan được phép mang tính kỹ thuật.
5. **Viết `plan.md`** tại `.agents/workflow/<feature-slug>/plan.md`, dựa trên
   `.agents/templates/plan-template.md`: mục tiêu, tham chiếu SDD, phạm vi kỹ thuật, rủi
   ro, và danh sách task **tĩnh** (id, title, thứ tự, `depends_on`). Không bao giờ thêm
   cột status — status chỉ nằm trong từng task file.
6. **Chia plan thành các task.** Mỗi task nên đủ nhỏ để developer hoàn thành và reviewer
   review trong một lượt, đồng thời ánh xạ tới tiêu chí hoàn thành cụ thể, có thể kiểm chứng.
   Sắp xếp thứ tự sao cho mỗi task để lại codebase ở trạng thái hoạt động được; dùng
   `depends_on` cho những gì thực sự không thể bắt đầu trước khi task khác hoàn thành.
7. **Viết từng task file** tại `.agents/workflow/<feature-slug>/tasks/<id>-<slug>.md`, từ
   `.agents/templates/task-template.md`, điền đúng trách nhiệm từng mục — Mục tiêu, Phạm vi
   thay đổi, Tiêu chí hoàn thành, Verification (lệnh test/lint/build dự kiến), Ghi chú kỹ
   thuật, và `sdd_ref` (trỏ tới mục liên quan trong SDD) — theo đúng định nghĩa ở "Trách
   nhiệm từng mục trong Task" trong `.agents/docs/workflow.md`. Trong Ghi chú kỹ thuật, đánh
   dấu `**Bắt buộc:**` trước những ràng buộc developer phải tuân theo (thường vì một task
   khác phụ thuộc vào đúng API/contract đó); phần còn lại chỉ là đề xuất. Để trống Developer
   Notes và Review Feedback — hai mục này được các vai trò khác điền sau.
8. **Đặt `status` ban đầu.** Mọi task nhận `status: pending`. "Sẵn sàng cho developer" là
   điều kiện tính từ `depends_on` (xem "Máy trạng thái của task" trong
   `.agents/docs/workflow.md`), nên chỉ cần đảm bảo thứ tự và `depends_on` đúng.
9. **Cập nhật con trỏ feature đang hoạt động.** Ghi feature-slug này vào
   `.agents/workflow/current-feature` (ghi đè nếu khác giá trị hiện tại), để skill
   `developer` chạy tiếp theo tự tìm thấy task mà không cần được truyền đường dẫn.
10. **Báo hoàn tất và gợi ý bước tiếp theo**, chuyển sang `developer`: mở (hoặc dùng lại)
    phiên chat của CLI AI đang dùng (OpenCode, Claude Code, Codex, ...) trong project này,
    gửi "Hãy đóng vai trò `developer` theo `.agents/skills/developer/SKILL.md` và tiếp tục
    xử lý feature này".

## Output

- Một `plan.md` trong `.agents/workflow/<feature-slug>/`.
- Một task file cho mỗi task trong `.agents/workflow/<feature-slug>/tasks/`.
- `.agents/workflow/current-feature`, ghi đè bằng feature-slug vừa dùng.
- Gợi ý bước tiếp theo (chuyển sang `developer`, theo hướng dẫn ở bước 10).

Skill này không sửa SDD và không viết source code.
