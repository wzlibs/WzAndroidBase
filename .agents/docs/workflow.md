# Quy tắc Workflow

Đây là hợp đồng chung cho 4 skill: `analyst`, `architect`, `developer`, và `overview`.
Workflow dùng artifact trong project để handoff giữa các phiên agent, không dựa vào lịch sử
hội thoại.

## Pipeline

```text
Requirement → SDD (analyst) → Plan + Tasks (architect) → Development (developer) → done
```

- `analyst` tạo/cập nhật SDD nghiệp vụ.
- `architect` chuyển SDD thành `plan.md` và các task file.
- `developer` triển khai toàn bộ task theo thứ tự/dependency, tự verify, cập nhật task
  thành `done`, và commit checkpoint sau từng task/fix.
- `overview` chỉ đọc artifact để báo cáo trạng thái và gợi ý bước tiếp theo.

## Artifact

- **SDD**: `docs/sdd/<feature-slug>.md`, mô tả hành vi sản phẩm dài hạn bằng ngôn ngữ nghiệp
  vụ. Không ghi chi tiết triển khai, đường dẫn file, API shape, schema, class/function, hoặc
  danh sách task.
- **Plan và Task**: `.agents/workflow/<feature-slug>/`, phục vụ triển khai. `plan.md` chứa
  thông tin tĩnh; task file chứa trạng thái hiện tại.
- **Feature pointer**: `.agents/workflow/current-feature`, đúng 1 dòng chứa feature-slug
  đang active.

## Task File

Frontmatter bắt buộc:

```yaml
id: "01"
title: <title>
status: pending
depends_on: []
sdd_ref: docs/sdd/<feature-slug>.md#<section>
```

`status` chỉ có 3 giá trị:

```text
pending → in_progress → done
```

- `pending`: chưa làm.
- `in_progress`: Developer đang làm hoặc đang tiếp tục một lượt bị ngắt.
- `done`: Developer đã implement, verify, cập nhật Developer Notes, và commit checkpoint.

Task sẵn sàng cho Developer khi `status == pending` và mọi task trong `depends_on` đều
`done`. Feature hoàn tất khi mọi task đều `done`.

Các section cần có trong mỗi task:

- **Mục tiêu**: outcome/behavior sau task, không phải cách triển khai.
- **Phạm vi thay đổi**: file/module/khu vực dự kiến thay đổi và ranh giới ngoài phạm vi.
- **Tiêu chí hoàn thành**: kết quả quan sát/kiểm chứng được.
- **Verification**: lệnh test/lint/build dự kiến.
- **Ghi chú kỹ thuật**: technical plan, contract bắt buộc, dependency, constraint.
- **Developer Notes**: thực tế đã thay đổi, đã kiểm chứng, deviation/vấn đề còn lại.

Nếu verification diện rộng có failure không thuộc phạm vi task, Developer phải ghi rõ bằng
chứng failure đó không phát sinh từ task hiện tại.

## Quyền Sở Hữu

| Skill | Được sửa |
|---|---|
| analyst | đúng 1 file `docs/sdd/<slug>.md` |
| architect | `.agents/workflow/<slug>/plan.md`, `.agents/workflow/<slug>/tasks/*.md`, `.agents/workflow/current-feature` |
| developer | source code trong phạm vi feature, task file đang xử lý, `.agents/workflow/current-feature`, git commit checkpoint |
| overview | không sửa gì |

`plan.md` không chứa status. Task status chỉ nằm trong frontmatter task file.

## Handoff

- `analyst` không đọc/ghi `current-feature`.
- `architect` ghi `current-feature` bằng slug vừa lập plan.
- `developer` đọc `current-feature` nếu người dùng không truyền feature/task rõ ràng, rồi tự
  tìm task sẵn sàng theo `plan.md`.
- `overview` đọc `current-feature`, SDD, plan và task để báo cáo trạng thái.

Nếu có nhiều feature song song, người dùng nên truyền slug rõ ràng thay vì dựa vào
`current-feature`.

## Quy Tắc Cứng

- Developer chạy toàn feature theo mặc định, không dừng chỉ vì một task vừa xong.
- Developer phải verify trước khi đặt task `done`.
- Developer commit checkpoint sau từng task/fix đã verify.
- Không sửa SDD trong architect/developer/overview.
- Không nhân bản task status ra `plan.md` hoặc file khác.
- Không rewrite lịch sử git để sửa checkpoint đã tạo; tạo commit/fix mới.
- Khi một skill gợi ý bước tiếp theo, trả nguyên văn câu lệnh role để người dùng copy được.
- Ưu tiên tái sử dụng convention/base class/thành phần dùng chung đã có trong codebase.
