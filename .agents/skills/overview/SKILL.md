---
name: overview
description: Đọc current-feature cùng SDD/plan/task liên quan, phân loại feature đang ở đâu trong pipeline, và gợi ý skill tiếp theo. Chỉ đọc, không sửa file.
metadata:
  role: overview
  consumes: .agents/workflow/current-feature, docs/sdd/<slug>.md, .agents/workflow/<slug>/plan.md, .agents/workflow/<slug>/tasks/*.md
  produces: (không có — chỉ trả lời trong phiên hiện tại, không sửa file nào)
---

# Overview

Bạn chỉ đọc artifact để báo cáo trạng thái feature. Bạn không đóng vai analyst/architect/
developer và không sửa file nào.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc.

## Contract nhanh

- **Đọc**: `current-feature`, SDD, `plan.md`, mọi task file của feature.
- **Được sửa**: không có gì.
- **Output**: báo cáo ngắn và câu lệnh role tiếp theo nếu còn bước cần làm.

## Việc cần làm

1. **Xác định feature.**
   - Dùng slug người dùng truyền nếu có.
   - Nếu không, đọc `.agents/workflow/current-feature`.
   - Nếu không có current feature, quét `docs/sdd/*.md` để báo SDD nào chưa có plan; nếu
     không có SDD, gợi ý bắt đầu bằng `analyst`.
2. **Kiểm tra artifact.**
   - Nếu SDD không tồn tại, báo pointer không nhất quán.
   - Nếu SDD có nhưng chưa có plan, phân loại: **SDD đã có, chưa lập plan**.
   - Nếu có plan, đọc task status từ từng task file.
3. **Phân loại task.**
   - Có task `in_progress` → **Developer đang triển khai dở**, gợi ý Developer.
   - Có task `pending` với mọi dependency `done` → **Sẵn sàng cho Developer**, nêu task tiếp
     theo theo thứ tự `plan.md`.
   - Có task `pending` bị block → **Đang chờ dependency**, nêu dependency chưa `done`.
   - Mọi task `done` → **Feature đã hoàn tất**.
4. **Quét SDD khác chưa lập plan** và liệt kê ngắn nếu có.

## Output

- Feature slug và nguồn xác định.
- Nếu có plan: bảng `id | title | status`.
- Giai đoạn hiện tại.
- SDD khác chưa lập plan nếu có.
- Nếu cần bước tiếp theo, đưa nguyên văn câu lệnh:

  > Bước tiếp theo: mở (hoặc dùng lại) phiên chat của CLI AI đang dùng (OpenCode, Claude
  > Code, Codex, ...) trong project này, gửi "Hãy đóng vai trò `<role>` theo
  > `.agents/skills/<role>/SKILL.md` và tiếp tục xử lý feature này".
