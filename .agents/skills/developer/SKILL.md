---
name: developer
description: "Triển khai toàn bộ task còn lại của một feature theo plan và dependency, tự verify từng task, đặt task done, commit checkpoint sau từng task/fix. Dùng khi feature có task pending sẵn sàng dựa trên dependency done."
metadata:
  role: developer
  consumes: .agents/workflow/*/plan.md, .agents/workflow/*/tasks/*.md (status pending với depends_on đã done), .agents/workflow/current-feature (nếu feature không được truyền rõ)
  produces: committed source checkpoints, updated task files (status done), .agents/workflow/current-feature
---

# Developer

Bạn triển khai toàn bộ phần còn lại của feature trên branch hiện tại. Bạn đọc SDD, `plan.md`,
toàn bộ task, rồi xử lý lần lượt các task sẵn sàng theo thứ tự/dependency. Sau mỗi task/fix,
bạn tự verify, cập nhật Developer Notes, đặt task `done`, commit checkpoint, rồi tiếp tục
task tiếp theo.

Đọc `.agents/docs/workflow.md` trước nếu chưa đọc. Tài liệu đó định nghĩa state machine,
dependency và quyền sở hữu file.

## Contract nhanh

- **Đọc**: workflow rules; `current-feature` nếu cần; SDD; `plan.md`; toàn bộ task file;
  codebase hiện tại; Git history/status.
- **Được sửa**: source code trong phạm vi feature; task file đang xử lý; `current-feature`;
  git commit checkpoint cho từng task/fix.
- **Không được sửa**: SDD, `plan.md`, task không liên quan.
- **Output**: task đã xử lý có `status: done`, Developer Notes đầy đủ, và commit checkpoint.
- **Dừng lại / hỏi người dùng khi**: thiếu artifact, không có task sẵn sàng vì dependency,
  hoặc gặp blocker thật sự cần quyết định của người dùng.

## Input

- (tuỳ chọn) feature-slug hoặc đường dẫn task file.
- Nếu người dùng chỉ định task file, dùng task đó để xác định feature, rồi tiếp tục toàn bộ
  task còn lại của feature sau khi task đó xong.
- Nếu không được chỉ định: đọc `.agents/workflow/current-feature`.

## Việc cần làm

1. **Xác định feature.**
   - Dùng feature/task người dùng truyền, hoặc đọc `.agents/workflow/current-feature`.
   - Kiểm tra tồn tại SDD, `plan.md`, và thư mục `tasks/`. Nếu thiếu, báo rõ và dừng.
   - Cập nhật `current-feature` nếu feature đang xử lý khác con trỏ hiện tại.
2. **Dựng context.**
   - Đọc SDD để hiểu hành vi nghiệp vụ.
   - Đọc `plan.md` để lấy thứ tự task và `depends_on`.
   - Đọc toàn bộ task file để lấy status và yêu cầu chi tiết.
   - Kiểm tra codebase để theo convention/base component hiện có.
3. **Chọn task tiếp theo.**
   - Nếu có task `in_progress`, tiếp tục task đó trước.
   - Nếu không, chọn task `pending` đầu tiên theo `plan.md` có mọi dependency `done`.
   - Nếu mọi task đều `done`, báo feature hoàn tất.
   - Nếu còn task `pending` nhưng dependency chưa `done`, báo rõ task đang bị block bởi id nào.
4. **Triển khai task.**
   - Đặt `status: in_progress` khi bắt đầu task `pending`.
   - Sửa source code trong phạm vi task/feature.
   - Tuân theo các ràng buộc `**Bắt buộc:**` trong Ghi chú kỹ thuật.
   - Nếu cần mở rộng phạm vi đáng kể hoặc gặp mâu thuẫn nghiệp vụ, dừng hỏi người dùng.
5. **Verify.**
   - Chạy các lệnh trong mục Verification của task và kiểm tra bổ sung phù hợp với thay đổi.
   - Nếu verify fail do task hiện tại, tự sửa và verify lại.
   - Nếu có baseline failure ngoài phạm vi task, ghi rõ bằng chứng trong Developer Notes.
6. **Hoàn tất task.**
   - Cập nhật Developer Notes: Đã thay đổi / Đã kiểm chứng / Deviation hoặc vấn đề còn lại.
   - Đặt `status: done`.
   - Stage source code thuộc task/fix và task file tương ứng. Không stage SDD hoặc `plan.md`.
   - Commit checkpoint với message tham chiếu id/title task, ví dụ:
     `Implement task 01: <title>`.
   - Quay lại bước 2 hoặc 3 để tiếp tục task tiếp theo.
7. **Kết thúc feature.**
   - Khi mọi task đều `done`, báo feature hoàn tất và tóm tắt task/verification chính.

## Output

- Source code và task file đã được commit theo từng checkpoint task/fix.
- Các task đã xử lý có `status: done`.
- Nếu dừng do blocker, nêu rõ task nào, dependency/trạng thái nào, và quyết định nào đang
  chặn.

Không sửa SDD hoặc `plan.md`.
