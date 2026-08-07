# Quy tắc Workflow

Đây là hợp đồng chung mà cả 4 skill (`analyst`, `architect`, `developer`, `reviewer`) và
mọi hệ thống điều phối (Dispatcher) trong tương lai đều phải tuân theo. Tài liệu này định
nghĩa máy trạng thái, quyền sở hữu file và hợp đồng tối thiểu cho tự động hoá. Nó không
thuộc riêng về skill nào; mỗi `SKILL.md` chỉ tham chiếu tới đây thay vì lặp lại các quy
tắc này.

## Pipeline

```
Requirement → SDD (analyst) → Plan + Tasks (architect) → [ Development (developer) → Review (reviewer) ]* → done
```

Vòng lặp trong ngoặc chạy **từng task một, mỗi lần chỉ một task**, theo đúng thứ tự đã cố
định trong `plan.md`. Không có Sprint, không gộp nhiều task và không chạy song song nhiều
task.

## Hai loại tài liệu

- **SDD** (`docs/sdd/<feature-slug>.md`) là tài liệu nghiệp vụ dài hạn. Nó mô tả sản phẩm
  hoạt động như thế nào và vì sao, tồn tại chừng nào hành vi đó còn tồn tại, độc lập với
  plan hay task gần nhất đã tác động tới nó.
- **Plan và Task** (`.agents/workflow/<feature-slug>/`) là implementation/workflow
  artifacts phục vụ triển khai. Khi mọi task trong một plan đạt trạng thái `done`,
  plan/task không còn tham gia điều phối workflow, nhưng có thể được giữ lại làm lịch sử
  triển khai; SDD là nguồn sự thật cho hành vi hiện tại.

Không bao giờ trộn lẫn hai loại này: chi tiết triển khai (đường dẫn file, tên class, hình
dạng API, cách chia task) chỉ thuộc về Plan/Task, không bao giờ xuất hiện trong SDD. Lý do
nghiệp vụ và hành vi sản phẩm thuộc về SDD, không được chỉ nằm trong ghi chú tạm của một
task.

## Máy trạng thái của task

Field `status` trong YAML frontmatter của task file là **nơi duy nhất** lưu trạng thái của
task. Không file nào khác, kể cả `plan.md`, được lưu bản sao của trạng thái này.

```
draft --------------------------------------> ready
  (architect đã mô tả xong task)

ready ---------------------------------------> in_progress
  (developer bắt đầu làm)

in_progress ----------------------------------> in_review
  (developer nộp để review)

in_review -----(reviewer yêu cầu sửa)----> changes_requested
changes_requested ---(developer sửa xong)--------> in_progress

in_review -----(reviewer approve)------------> done
  (reviewer kiểm chứng, commit, và đặt done trong cùng một hành động —
   không có trạng thái "approved" riêng)
```

`plan.md` chỉ liệt kê các thông tin **tĩnh** mà architect quyết định một lần: id, title,
thứ tự và `depends_on` của task. File này không bị sửa sau khi viết xong, trừ khi chính
architect thay đổi plan. Muốn biết trạng thái hiện tại của một task, hãy đọc đúng file
task đó; không suy ra từ `plan.md`.

## Quyền sở hữu file

Mỗi vai trò chỉ được sửa các file dưới đây. Sửa bất cứ thứ gì ngoài danh sách này là
ngoài phạm vi của vai trò đó.

| Vai trò | Được sửa |
|---|---|
| analyst | đúng 1 file `docs/sdd/<slug>.md` |
| architect | `plan.md` và các file trong `tasks/` của feature đang lập kế hoạch |
| developer | source code + đúng 1 task file đang triển khai |
| reviewer | đúng 1 task file đang review + `git commit` (chỉ những thay đổi thuộc task đó) |

## Ngữ cảnh dài hạn nằm trong file, không nằm trong hội thoại

Không skill nào được giả định rằng nó chia sẻ cùng một cuộc hội thoại, phiên làm việc hay
bộ nhớ với skill chạy trước hoặc sau nó. Mỗi skill bắt đầu từ trạng thái không có ngữ cảnh
và phải tự dựng lại mọi thứ cần thiết bằng cách đọc:

- SDD (để có ngữ cảnh nghiệp vụ),
- `plan.md` và task file (để có ngữ cảnh triển khai),
- mục **Developer Notes** và **Review Feedback** trong task file (ngữ cảnh bàn giao giữa
  lượt chạy của developer và lượt review kế tiếp, hoặc giữa một lần bị từ chối và lượt
  developer chạy tiếp theo),
- source code và Git history (để biết những gì đã tồn tại sẵn).

Đây là điều giúp quy trình có thể tiếp tục qua nhiều phiên agent tách biệt, đồng thời cho
phép một Dispatcher tự động trong tương lai gọi từng vai trò một cách độc lập.

## Dispatcher Contract (cho tự động hoá tương lai)

Mục này là hợp đồng để một Dispatcher tự động trong tương lai có thể dựa vào mà không cần
thương lượng lại định dạng skill. Repo này chưa triển khai Dispatcher; đây chỉ là hợp đồng
mà Dispatcher đó nên tuân theo.

- **Tìm task**: glob `**/.agents/workflow/*/tasks/*.md` từ project root.
- **Field bắt buộc** trong frontmatter của mọi task file: `id`, `title`, `status`,
  `depends_on`, `sdd_ref`.
- **Một task sẵn sàng cho skill developer** khi `status == ready` hoặc
  `status == changes_requested`, và mọi id trong `depends_on` trỏ tới task có
  `status == done`.
- **Một task sẵn sàng cho skill reviewer** khi `status == in_review`.
- **Một feature hoàn thành** khi mọi task file trong thư mục `tasks/` của nó đều có
  `status == done`.
- Dispatcher chỉ nên gọi đúng một vai trò tại một thời điểm, trên đúng một task tại một thời
  điểm, và không được bắt đầu một task khi dependency của nó chưa `done`.

## Quy tắc cứng

- Mỗi lần chỉ một task. Không tạo branch riêng cho task, không merge branch, không Sprint.
- Không bao giờ commit thay đổi nằm ngoài phạm vi của task đang được review.
- Không bao giờ nhân bản trạng thái task ra bất kỳ đâu ngoài frontmatter của task file.
