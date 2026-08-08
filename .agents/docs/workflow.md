# Quy tắc Workflow

Đây là hợp đồng chung mà cả 4 skill (`analyst`, `architect`, `developer`, `reviewer`) và
Dispatcher đều phải tuân theo. Tài liệu này định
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

## Trách nhiệm từng mục trong Task

Mỗi mục trong task file trả lời đúng một câu hỏi; nội dung không được lẫn giữa các mục.

- **Mục tiêu**: trả lời "sau task này, hệ thống có thêm khả năng gì?" — outcome/behavior ở
  mức cao. Được nêu tên component nếu cần để xác định phạm vi. Không chứa constructor/method
  signature, framework/operator, DI annotation, hay kiểu dữ liệu nội bộ.
- **Phạm vi thay đổi**: ranh giới diff — file/module dự kiến tạo hoặc sửa, phần nào cố ý để
  task sau, phần nào explicitly out-of-scope.
- **Tiêu chí hoàn thành**: behavior/result quan sát và kiểm chứng được để kết luận task đã
  đạt Mục tiêu; có automated test; không tạo regression mới. Không phải nơi ghi
  implementation instruction (constructor nhận gì, kiểu Flow, fake nào...) trừ khi đó là
  architectural/API contract bắt buộc phải nghiệm thu.
- **Verification**: lệnh test/lint/build dự kiến để xác nhận task — tách khỏi Tiêu chí hoàn
  thành, không phải acceptance criterion nghiệp vụ.
- **Ghi chú kỹ thuật**: nơi duy nhất chứa đầy đủ technical planning — class/interface,
  method/API contract, dependency, DI, coroutine/Flow, architecture decision, implementation
  constraint, cách test phù hợp, lưu ý integration với task trước/sau. Architect đánh dấu rõ
  phần nào là `**Bắt buộc:**` (developer phải tuân theo, thường vì task khác phụ thuộc vào
  đúng API/contract đó) — phần còn lại là đề xuất, developer được phép chọn cách khác nếu
  vẫn đạt Mục tiêu và Tiêu chí hoàn thành.
- **Developer Notes**: 3 mục con cố định — Đã thay đổi / Đã kiểm chứng / Deviation hoặc vấn
  đề còn lại (nếu có). Mô tả thực tế đã làm, không copy lại toàn bộ task specification.
- **Review Feedback**: chính xác điều gì sai và cần sửa gì khi reviewer yêu cầu thay đổi.

**Xử lý baseline failure khi verify**: một task verify đạt khi mọi kiểm tra thuộc phạm vi
thay đổi của task pass, và không phát sinh failure mới so với trước khi task bắt đầu. Nếu
verification diện rộng (vd. chạy toàn bộ test suite) có failure đã tồn tại từ trước,
Developer phải nêu rõ trong "Đã kiểm chứng" những failure đó kèm bằng chứng chúng đã tồn
tại trước task (không do thay đổi của task này gây ra). Reviewer phải tự xác minh bằng
chứng đó trước khi approve — không được mặc nhiên coi một acceptance criterion là đạt chỉ
dựa trên nhận định của Developer.

## Máy trạng thái của task

Field `status` trong YAML frontmatter của task file là **nơi duy nhất** lưu trạng thái của
task. Không file nào khác, kể cả `plan.md`, được lưu bản sao của trạng thái này.

Enum `status` có 5 giá trị: `pending | in_progress | in_review | changes_requested | done`.

Một task **sẵn sàng cho developer** khi `status == pending` (hoặc `status ==
changes_requested`) **và** mọi id trong `depends_on` đều trỏ tới task có `status == done`.
Đây là điều kiện được tính từ `depends_on` mỗi lần cần biết, không phải một giá trị status
riêng.

```
pending ---------------------------------------> in_progress
  (developer bắt đầu triển khai — khi status==pending và mọi depends_on đã done,
   xem điều kiện ở trên)

in_progress ----------------------------------> in_review
  (developer đã làm/sửa xong, hoàn tất verification và nộp lại cho reviewer)

in_review -----(reviewer yêu cầu sửa)----> changes_requested
changes_requested ---(developer bắt đầu xử lý Review Feedback)-----> in_progress

in_review -----(reviewer kiểm chứng và approve)-----> done
  (reviewer đặt done trước khi stage, rồi commit task file cùng thay đổi được approve;
   không có trạng thái "approved" riêng)
```

Architect khởi tạo mọi task, kể cả task đầu tiên trong plan, với `status: pending`. Task
nào có `depends_on` rỗng thì ngay lập tức thoả điều kiện "sẵn sàng" ở trên; task nào có
`depends_on` thì tự động thoả điều kiện đó ngay khi task phụ thuộc chuyển sang `done`.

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

## Handoff tự động giữa các role

Người dùng không nên phải tự tay truyền đường dẫn SDD/plan/task giữa các bước. Cơ chế dưới
đây cho phép mỗi skill tự phát hiện artifact cần xử lý khi không được truyền tham số rõ
ràng — mà không cần một skill điều phối trung tâm nào.

**Con trỏ `current-feature`**: `.agents/workflow/current-feature` là một file text thuần,
đúng 1 dòng, chứa feature-slug đang được thao tác gần nhất (vd. `premium-sync`). Nó giống
`HEAD` của git: chỉ trỏ tới *feature nào*, không lưu trạng thái task — không vi phạm
nguyên tắc "task file là nguồn sự thật duy nhất cho status" ở trên.

- **Ghi**: bất kỳ skill nào hành động trên một feature — dù tự phát hiện hay được truyền
  tham số rõ ràng — đều ghi đè file này bằng đúng slug đó ở cuối lượt chạy, nếu khác giá
  trị hiện tại.
- **Đọc**: `architect`, `developer`, `reviewer` đọc file này khi không được truyền rõ
  SDD/feature-slug/task path. `analyst` không cần đọc nó (luôn tự xác định domain từ yêu
  cầu người dùng), nhưng luôn ghi con trỏ sau khi tạo/cập nhật SDD.
- **Override tường minh**: người dùng luôn có thể truyền thẳng đường dẫn SDD, feature-slug,
  hoặc đường dẫn task file; khi đó skill dùng ngay giá trị đó, bỏ qua bước tự phát hiện, và
  vẫn cập nhật con trỏ theo giá trị đó ở cuối lượt chạy.

**Luật tự phát hiện theo từng skill:**

- *architect* (không được truyền SDD rõ ràng): đọc `current-feature`; nếu slug đó có
  `docs/sdd/<slug>.md` tồn tại, dùng nó. Nếu con trỏ không có/không hợp lệ, quét
  `docs/sdd/*.md`, lọc ra SDD nào **chưa có** `.agents/workflow/<slug>/plan.md`. Đúng 1 kết
  quả → dùng ngay, không hỏi. Nhiều hơn 1 → hỏi người dùng chọn 1. Không có kết quả nào →
  báo không có SDD nào cần lập plan, dừng lại.
- *developer* / *reviewer* (không được truyền task rõ ràng): đọc `current-feature` để biết
  quét thư mục `.agents/workflow/<slug>/tasks/` nào, rồi áp dụng đúng điều kiện đã có sẵn ở
  mục "Dispatcher Contract" bên dưới (developer: `pending`/`changes_requested` với mọi
  `depends_on` đã `done`; reviewer: `in_review`). Nếu con trỏ không có, hoặc không tìm thấy
  task phù hợp trong feature đó, báo rõ cho người dùng thay vì tự ý tìm sang feature khác.

**Giới hạn đã biết**: cơ chế này giả định tại một thời điểm chỉ có một feature đang được
triển khai chủ động — khớp nguyên tắc "một task tại một thời điểm" ở trên. Muốn làm song
song nhiều feature, luôn truyền slug/đường dẫn rõ ràng thay vì dựa vào con trỏ.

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
phép Dispatcher gọi từng vai trò một cách độc lập.

## Dispatcher Contract

Mục này là hợp đồng để Dispatcher tự động có thể dựa vào mà không cần thương lượng lại định
dạng skill. Dispatcher triển khai trong package này phải tuân theo các quy tắc dưới đây.

- **Tìm task**: glob `**/.agents/workflow/*/tasks/*.md` từ project root.
- **Field bắt buộc** trong frontmatter của mọi task file: `id`, `title`, `status`,
  `depends_on`, `sdd_ref`.
- **Một task sẵn sàng cho skill developer** khi `status == pending` hoặc
  `status == changes_requested`, và mọi id trong `depends_on` trỏ tới task có
  `status == done`.
- **Một task sẵn sàng cho skill reviewer** khi `status == in_review`.
- **Một feature hoàn thành** khi mọi task file trong thư mục `tasks/` của nó đều có
  `status == done`.
- Dispatcher chỉ nên gọi đúng một vai trò tại một thời điểm, trên đúng một task tại một thời
  điểm, và không được bắt đầu một task khi dependency của nó chưa `done`.
- Một task chỉ được coi là hoàn tất khi Reviewer đã tạo commit mới sau khi approve. Commit đó
  phải chứa task file với `status: done`; chỉ đổi status trong working tree là chưa đủ.
- Nếu một lượt chạy bị gián đoạn khi task đang `in_progress`, Dispatcher phải dừng an toàn
  thay vì tự đoán trạng thái. Một lượt recovery có thể gọi lại Developer sau khi kiểm tra
  working tree; Developer tiếp tục từ thay đổi hiện có và không tự chuyển task sang
  `in_review` nếu chưa hoàn tất verification.
- Dispatcher nên có lock chống hai lượt điều phối cùng sửa một feature, giới hạn số vòng
  `Developer → Reviewer` và dừng khi agent kết thúc nhưng không cập nhật status như hợp đồng.
- `current-feature` (mục "Handoff tự động giữa các role" ở trên) chỉ là tiện ích cho việc
  gọi skill thủ công/tương tác. Một Dispatcher xử lý nhiều feature song song trong tương
  lai nên luôn truyền feature-slug tường minh cho từng lệnh gọi thay vì dựa vào con trỏ này.

## Quy tắc cứng

- Mỗi lần chỉ một task. Không tạo branch riêng cho task, không merge branch, không Sprint.
- Không bao giờ commit thay đổi nằm ngoài phạm vi của task đang được review.
- Không bao giờ nhân bản trạng thái task ra bất kỳ đâu ngoài frontmatter của task file.
- Con trỏ `current-feature` chỉ được ghi đè bằng feature-slug; không bao giờ dùng nó để
  suy luận hay lưu trạng thái của task.
