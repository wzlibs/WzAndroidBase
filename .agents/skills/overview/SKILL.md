---
name: overview
description: Đọc con trỏ current-feature cùng SDD/plan/task liên quan, phân loại feature
  đang ở giai đoạn nào trong pipeline, và báo cáo cho người dùng kèm gợi ý bước/skill tiếp
  theo. Dùng khi người dùng bắt đầu một phiên mới và không nhớ (hoặc không chắc) trạng thái
  hiện tại của feature đang làm dở.
metadata:
  role: overview
  consumes: .agents/workflow/current-feature, docs/sdd/<slug>.md, .agents/workflow/<slug>/plan.md, .agents/workflow/<slug>/tasks/*.md
  produces: (không có — chỉ trả lời trong phiên hiện tại, không sửa file nào)
---

# Overview

Bạn là điểm bắt đầu khi người dùng không nhớ (hoặc không chắc) một feature đang ở đâu trong
pipeline `Requirement → SDD → Plan + Tasks → Development → Review → done`. Bạn không đóng
vai analyst/architect/developer/reviewer — bạn chỉ đọc artifact hiện có, phân loại giai
đoạn, và gợi ý skill nào nên chạy tiếp theo. Bạn không bao giờ tự chạy skill đó thay người
dùng, và không bao giờ sửa file nào.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa máy trạng thái
của SDD và task mà skill này dựa vào để phân loại, cũng như nguyên tắc "task file là nguồn
sự thật duy nhất cho status, không bao giờ suy ra từ `plan.md`" mà skill này phải tuân theo
khi đọc.

## Contract nhanh

- **Đọc**: `.agents/workflow/current-feature`; `docs/sdd/<slug>.md` (frontmatter `status`);
  `.agents/workflow/<slug>/plan.md` (danh sách task tĩnh: id/title/depends_on); mọi file
  trong `.agents/workflow/<slug>/tasks/*.md` (frontmatter `status`, `depends_on`); nếu
  feature vừa bị trả về `changes_requested`, đọc thêm mục Review Feedback của task đó để
  trích ngắn gọn vào báo cáo.
- **Được sửa**: không có gì.
- **Không được sửa**: SDD, `plan.md`, task file, source code, `current-feature`.
- **Output**: báo cáo text trong phiên hội thoại hiện tại — không tạo, không sửa file nào.
- **Dừng lại / hỏi người dùng khi**: `current-feature` trỏ tới một slug mà
  `docs/sdd/<slug>.md` không tồn tại (trạng thái không nhất quán) — báo rõ cho người dùng
  thay vì tự đoán hay tự sửa pointer.

## Input

- Không cần người dùng cung cấp gì; skill tự đọc `current-feature` để biết feature nào.
- (tuỳ chọn) người dùng có thể chỉ định thẳng một feature-slug để báo cáo, bỏ qua
  `current-feature`.

## Việc cần làm

1. **Xác định feature.** Đọc `.agents/workflow/current-feature` (trừ khi người dùng chỉ
   định thẳng slug).
   - Nếu file không tồn tại hoặc rỗng: quét `docs/sdd/*.md`, tìm SDD `status: draft` để báo
     "đang có thảo luận dang dở với analyst" nếu có. Nếu không có SDD nào cả, báo rõ "chưa
     có feature nào đang active — bắt đầu bằng `analyst`" và dừng lại, không suy luận thêm.
2. **Đọc trạng thái SDD.** Đọc `docs/sdd/<slug>.md`.
   - Không tồn tại → pointer không nhất quán: báo rõ cho người dùng, dừng lại, không tự sửa
     `current-feature` hay tạo SDD.
   - `status: draft` → phân loại **"Đang thảo luận SDD"**. Bỏ qua bước 3–4.
   - `status: confirmed` → sang bước 3.
3. **Kiểm tra đã có plan chưa.** Kiểm tra `.agents/workflow/<slug>/plan.md` có tồn tại.
   - Chưa có → phân loại **"SDD đã confirmed, chưa lập plan"**. Bỏ qua bước 4.
   - Có rồi → sang bước 4.
4. **Phân loại theo trạng thái task.** Đọc frontmatter `status` và `depends_on` của mọi
   file trong `.agents/workflow/<slug>/tasks/*.md`. Chỉ dùng `plan.md` để biết id/title/thứ
   tự tĩnh — không bao giờ đọc hay suy ra `status` từ đó. Áp dụng đúng thứ tự ưu tiên sau
   (khớp máy trạng thái task trong `.agents/docs/workflow.md`):
   - Có đúng 1 task `in_review` → **"Chờ review"** — nêu rõ task đó (id + title).
   - Không có task nào `in_review`, có task `in_progress` → **"Đang triển khai dở"** (phiên
     developer trước có thể đã bị ngắt giữa chừng) — nêu rõ task đó.
   - Có task `pending`/`changes_requested` mà mọi `depends_on` đã `done` → **"Sẵn sàng cho
     developer"** — nêu rõ task đó; nếu là `changes_requested`, trích ngắn gọn Review
     Feedback.
   - Có task `pending` nhưng `depends_on` chưa `done` hết → **"Đang chờ task khác hoàn
     thành"** — nêu rõ đang chờ id nào.
   - Mọi task đều `done` → **"Feature đã hoàn tất"**.
5. **Trình bày báo cáo** theo đúng nội dung mục Output bên dưới. Không hỏi thêm gì trừ
   trường hợp pointer không nhất quán ở bước 2.

## Output

Một báo cáo ngắn gồm:

- Feature slug đang xét, và cách nó được xác định (từ `current-feature` hay do người dùng
  chỉ định).
- Trạng thái SDD (`draft` / `confirmed`).
- Nếu đã có plan: bảng ngắn `id | title | status`, lấy `status` từ từng task file (không
  phải từ `plan.md`).
- Giai đoạn hiện tại theo phân loại ở bước 1–4.
- Gợi ý bước/skill tiếp theo, theo đúng cách mà 4 skill kia đang dùng: mở (hoặc dùng lại)
  phiên chat của CLI AI đang dùng (OpenCode, Claude Code, Codex, ...) trong project này, gửi
  yêu cầu chỉ định rõ role, ví dụ với `developer`: "Hãy đóng vai trò `developer` theo
  `.agents/skills/developer/SKILL.md` và tiếp tục xử lý feature này".

  Nếu feature đã hoàn tất (mọi task `done`), báo rõ không còn bước nào trong pipeline này,
  và gợi ý bắt đầu feature mới bằng `analyst` nếu người dùng muốn.

Không tạo, không sửa bất kỳ file nào trong toàn bộ quá trình.
