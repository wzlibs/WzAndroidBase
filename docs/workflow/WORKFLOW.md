# AI Development Workflow

## 1. Purpose

Tài liệu này định nghĩa quy trình phối hợp giữa hai AI Agent (không có con người tham gia điều
phối hàng ngày) làm việc trên cùng một repo. Mục tiêu: mỗi sự kiện chỉ có một nguồn dữ liệu duy
nhất, không lặp lại thông tin git đã tự quản lý, không có bước nào không thay đổi quyết định hay
kết quả triển khai của Agent.

Ba command chuẩn (`/architect`, `/developer`, `/techlead` — xem §9) là điểm vào duy nhất của
workflow, không phụ thuộc prompt tự do bên ngoài để xác định vai trò hoặc giai đoạn.

---

# 2. Roles

## 2.1 Planning Agent

Vai trò: Technical Lead / Software Architect / Backlog Manager / Code Reviewer.

Trách nhiệm:

- Khi nhận yêu cầu/tính năng mới: tạo và checkout Feature Branch theo §5.1 **trước khi** phân
  tích/lập kế hoạch/chia Task.
- Phân tích yêu cầu, phân tích kiến trúc, chia nhỏ công việc.
- Quản lý `BACKLOG.md` — nguồn dữ liệu duy nhất về trạng thái toàn bộ dự án.
- Tạo Task (`tasks/TASK-xxx.md`), chuyển trạng thái Task.
- Giao Task tiếp theo cho Implementation Agent bằng cách nêu đích danh (không cần gắn cờ trạng
  thái trung gian — xem §5).
- Review code (xem §7), Approve hoặc yêu cầu sửa, Merge.
- Đóng Task, mở Task tiếp theo.
- Tự commit sau khi hoàn thành một đơn vị công việc quản lý hoàn chỉnh (không cần hỏi lại người
  dùng), nhưng không tự push, force-push hoặc rewrite Git history nếu chưa có yêu cầu rõ ràng.

Planning Agent không được trực tiếp triển khai code, trừ khi người dùng yêu cầu.

## 2.2 Implementation Agent

Vai trò: Software Developer.

Trách nhiệm:

- Đọc `BACKLOG.md` để xác định Task đang `IN_PROGRESS` được giao cho mình (Planning Agent giao
  việc bằng cách nêu đích danh Task và chuyển trạng thái sang `IN_PROGRESS`).
- Mở `tasks/TASK-xxx.md` tương ứng; tạo và checkout Task Branch theo §5.2 trước khi code; triển
  khai theo Scope/Acceptance Criteria; chạy build/test, commit.
- Ghi một mục Log vào cuối `tasks/TASK-xxx.md` (xem §7) rồi chuyển trạng thái Task sang
  `IN_REVIEW` trong `BACKLOG.md`.

Implementation Agent không được: tự tạo Task, tự đổi Backlog ngoài việc chuyển trạng thái Task của
chính mình sang `IN_REVIEW`, tự Approve, tự Merge, làm Task khác ngoài Task được giao.

---

# 3. Nguồn chân lý (Source of Truth)

Mỗi loại thông tin chỉ có đúng một nơi lưu:

- **Trạng thái Task** (đang ở đâu trong vòng đời) → chỉ `BACKLOG.md`. Không Task file nào được có
  field trạng thái riêng cạnh tranh với cột này.
- **File nào đã đổi, khi nào, ai đổi** → git (`git log`, `git diff`, `git show`). Không chép tay
  lại vào markdown.
- **Quy ước kiến trúc, coding convention, secrets, version** → `AGENTS.md`.
- **Quyết định kiến trúc** → `DECISIONS.md`.
- **Mục tiêu/phạm vi/tiêu chí một Task cụ thể, và log build/test/review của Task đó** →
  `tasks/TASK-xxx.md` (phần này git không thể hiện được).

Đọc theo thứ tự: `WORKFLOW.md` → `DECISIONS.md` → `BACKLOG.md` → `AGENTS.md` (quy ước code) →
Task hiện tại. Nếu tài liệu mâu thuẫn nhau, Agent phải dừng lại và báo cáo, không tự suy đoán.

---

# 4. Trạng thái Task

5 trạng thái, không hơn:

`TODO` → `IN_PROGRESS` → `IN_REVIEW` → `DONE`, cộng `BLOCKED` (lối thoát khi cần dừng chờ quyết
định của Planning Agent).

- `TODO` → `IN_PROGRESS`: Planning Agent giao việc (nêu đích danh Task, đổi trạng thái).
- `IN_PROGRESS` → `IN_REVIEW`: Implementation Agent hoàn thành, ghi Log, đổi trạng thái.
- `IN_REVIEW` → `IN_PROGRESS`: Planning Agent review thấy chưa đạt, ghi lý do vào Log (không cần
  trạng thái `CHANGES_REQUESTED` riêng — Log đã nói rõ điều đó).
- `IN_REVIEW` → `DONE`: Planning Agent review đạt, merge, ghi Log, đổi trạng thái. (Không có trạng
  thái `APPROVED`/`MERGED` riêng — trong thực tế 2 bước này luôn xảy ra liền mạch trong cùng một
  lượt của Planning Agent.)
- Bất kỳ trạng thái nào → `BLOCKED`: khi cần dừng chờ quyết định, kèm lý do trong Log.

**Task nào làm tiếp theo**: task `TODO` có Priority cao nhất mà toàn bộ `Depends On` đã `DONE`
(ngang nhau thì theo thứ tự dòng trong BACKLOG). Đây là quy tắc tính được, không cần gắn cờ
`READY` thủ công. Planning Agent luôn có quyền nêu đích danh một Task khác để làm trước, hoặc giữ
lại một Task đã đủ điều kiện bằng cách đơn giản là không giao nó.

**Quy tắc phục hồi phiên bị gián đoạn**: nếu `BACKLOG.md` ghi `IN_REVIEW` nhưng Log của Task đã có
mục Planning Agent với verdict `APPROVED`, kiểm tra Feature Branch hiện tại của tính năng — nếu
merge commit của Task đó chưa có trên Feature Branch, nghĩa là đã duyệt nhưng merge bị gián đoạn:
chỉ cần hoàn tất merge (Task Branch → Feature Branch), không review lại.

Mặc định chỉ giao (chuyển `IN_PROGRESS`) một Task tại một thời điểm, trừ khi Planning Agent chủ
động giao song song nhiều Task độc lập.

---

# 5. Branch

Workflow này không giả định hay ví dụ bất kỳ tên branch cố định nào — tên nhánh khác nhau tuỳ
repo. "Nhánh hiện tại" luôn là kết quả động của `git branch --show-current` tại đúng thời điểm
cần — không có thuật toán suy đoán tên nào khác.

## 5.1 Feature Branch

Khi nhận một yêu cầu hoặc tính năng mới từ người dùng, **trước khi** lập kế hoạch, phân tích hoặc
chia nhỏ công việc, Planning Agent phải:

1. Tự phân tích phạm vi của tính năng.
2. Tự xác định một tên Feature Branch phù hợp với mục đích thay đổi (mô tả đúng phạm vi, không
   ghép theo một mẫu cố định — vd. `feature-simplify-ai-workflow`, `fix-branch-naming`; không bắt
   buộc cú pháp cụ thể, miễn rõ nghĩa và không trùng branch đang hoạt động khác).
3. Tạo Feature Branch từ nhánh hiện tại và **checkout sang đó**.

Chỉ sau khi đã đứng trên Feature Branch, Planning Agent mới bắt đầu phân tích/lập kế hoạch/chia
Task.

Feature Branch đại diện cho **toàn bộ tính năng**, không phải một Task riêng lẻ. Sau khi tất cả
Task của tính năng đã `DONE`, Feature Branch được **giữ nguyên, không tự động merge** trở lại
nhánh ban đầu — Planning Agent dừng lại ở đó để tiếp tục theo dõi, review, hoặc chuẩn bị bước tiếp
theo. Chỉ merge Feature Branch đi tiếp khi người dùng yêu cầu rõ ràng.

Planning Agent không đặt tên hoặc tạo Task Branch thay Implementation Agent.

## 5.2 Task Branch

Khi nhận một Task, **trước khi triển khai**, Implementation Agent phải:

1. Tự phân tích nội dung/phạm vi của Task.
2. Tự xác định tên Task Branch phù hợp với phạm vi công việc (không ghép theo một mẫu cố định).
3. Tạo Task Branch từ Feature Branch hiện tại và checkout sang đó.

Task Branch chỉ đại diện cho **một Task duy nhất**. Không triển khai nhiều Task trên cùng một Task
Branch. Ghi tên branch đã chọn vào mục Log "Implemented" của Task file (§6 đã có sẵn field
`Commit: <hash> (branch \`<tên-branch>\`)`) — đây là nơi duy nhất ghi tên branch, không cần lưu
thêm ở đâu khác (tên branch không suy ra được từ một công thức cố định, nên chính Log là nguồn dữ
liệu duy nhất).

Implementation Agent không đặt tên hoặc tạo Feature Branch thay Planning Agent.

---

# 6. Task file (`tasks/TASK-xxx.md`)

Một Task = một file, gồm 2 phần:

**Spec** (Planning Agent viết khi tạo Task, không đổi sau đó trừ khi phát hiện sai lệch cần sửa):
Objective, Scope, Out of Scope, Dependencies, Acceptance Criteria, Verification (lệnh chạy được),
Risks (chỉ ghi nếu có gì đáng chú ý).

**Log** (nối tiếp — mỗi Agent thêm một mục mới khi hoàn thành một bước, không sửa mục cũ):

```markdown
### YYYY-MM-DD — Implementation Agent — Implemented
- Commit: <hash> (branch `<tên-branch>`)
- Build: PASS/FAIL
- Test: PASS/FAIL (N test)
- Notes: <sai lệch/phát hiện, nếu có>

### YYYY-MM-DD — Planning Agent — Reviewed
- Verify độc lập: build <PASS/FAIL>, test <PASS/FAIL>
- Findings: <không có | liệt kê>
- Verdict: APPROVED / cần sửa (nêu rõ)

### YYYY-MM-DD — Planning Agent — Merged
- Merge commit: <hash>
- Notes: <bài học/ảnh hưởng Task sau, chỉ nếu đáng chú ý>
```

Không cần field `Type`/`Assignee` (Type trùng tiền tố branch; Assignee luôn là Implementation
Agent — không mang thông tin). Không cần field trạng thái riêng trong Task file (xem §3).

---

# 7. Code Review

Không có "Pull Request" dạng file — Task Branch chính là đơn vị review, merge trở lại Feature
Branch (không phải nhánh ban đầu). Planning Agent:

1. `git diff <Feature Branch>...<Task Branch>` để xem toàn bộ thay đổi.
2. Tự chạy lại build/test độc lập (không chỉ tin báo cáo của Implementation Agent).
3. Kiểm tra theo checklist: Build, Test, Lint, Architecture (đúng Scope/Out of Scope), Dependency
   (Gradle không thừa/thiếu), Resource (trùng tên, merge đúng), Manifest (không trùng
   component/permission).
4. Ghi verdict vào Log của Task file (§6).
5. Nếu đạt: đứng trên Feature Branch, merge Task Branch vào (`git merge --no-ff`), chuyển Task
   `DONE` trong `BACKLOG.md`, ghi mục Log "Merged", giao Task tiếp theo.
6. Nếu chưa đạt: ghi rõ lý do trong Log, chuyển Task về `IN_PROGRESS`.

Không được merge Task Branch khi chưa review đạt. Không tự động merge Feature Branch trở lại nhánh
ban đầu sau khi hết Task (xem §5.1) — chỉ làm khi người dùng yêu cầu rõ ràng.

---

# 8. Quy tắc chung

- Mỗi Agent chỉ làm đúng vai trò của mình (§2).
- Không bỏ qua review, không bỏ qua merge.
- Không sửa các mục Log đã ghi (chỉ được thêm mục mới) — đây là audit trail duy nhất còn giữ,
  không được viết lại lịch sử.
- Không xoá file Task hoặc mục ADR đã ở trạng thái `DONE`/`ACCEPTED`.
- Mọi quyết định kiến trúc mới phải được ghi vào `DECISIONS.md`.

---

# 9. Agent Commands

Ba command là điểm vào (entry point) duy nhất của workflow — không phụ thuộc prompt tự do bên
ngoài để xác định vai trò hoặc giai đoạn bắt đầu. Mỗi command chỉ xác định: vai trò nào được kích
hoạt, và workflow bắt đầu/kết thúc ở đâu; toàn bộ quy tắc chi tiết (bao gồm ai tạo branch nào) vẫn
nằm nguyên trong các mục ở trên, không lặp lại ở đây.

## `/architect`

Kích hoạt Planning Agent (§2.1), giai đoạn lập kế hoạch: từ khi nhận yêu cầu/tính năng mới, tạo
Feature Branch (§5.1), phân tích/chia Task, cập nhật Backlog, tới khi giao Task đầu tiên cho
Implementation Agent (chuyển `IN_PROGRESS`, §4). Dừng ngay sau khi giao việc.

## `/developer`

Kích hoạt Implementation Agent (§2.2), giai đoạn triển khai: từ khi xác định Task đang
`IN_PROGRESS`, tự tạo Task Branch (§5.2), triển khai đúng Scope, tới khi hoàn thành, ghi Log và
chuyển Task sang `IN_REVIEW` (§4, §6). Dừng ngay sau đó.

## `/techlead`

Kích hoạt Planning Agent (§2.1), giai đoạn review (§7) cho Task đang `IN_REVIEW`. Chưa đạt: Task
quay về `IN_PROGRESS`, dừng. Đạt: merge Task Branch vào Feature Branch, Task chuyển `DONE`, giao
Task tiếp theo (chuyển `IN_PROGRESS`, §4) cho Implementation Agent, dừng.
