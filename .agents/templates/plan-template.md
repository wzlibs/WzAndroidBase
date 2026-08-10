<!--
Copy file này thành .agents/workflow/<feature-slug>/plan.md rồi điền nội dung.

Đây là tài liệu phục vụ triển khai, do skill architect viết và sở hữu. Khác với SDD, file
này được phép chứa chi tiết kỹ thuật. Nó chỉ liệt kê thông tin TĨNH về task (id, title,
thứ tự, dependency), không bao giờ chứa `status` của task. `status` chỉ nằm trong frontmatter
của từng task file; xem docs/workflow.md.

Xoá khối comment này sau khi viết xong plan.
-->

# Plan: <Tên tính năng / Nghiệp vụ>

## Mục tiêu

Plan này triển khai điều gì, trong 1-2 câu.

## Tham chiếu SDD

- `docs/sdd/<feature-slug>.md`

## Phạm vi kỹ thuật

Cách tiếp cận ở mức tổng quan: phần nào của codebase bị ảnh hưởng, module/service nào liên
quan, và chiến lược triển khai tổng thể. Đường dẫn file, tên module, cấu trúc API đều phù
hợp ở đây.

## Rủi ro / câu hỏi còn mở

Bất cứ điều gì có thể làm thay đổi cách tiếp cận giữa chừng, hoặc điều Developer cần lưu ý
khi triển khai toàn feature.

## Danh sách Task

Chỉ liệt kê thông tin tĩnh: thứ tự và dependency, do architect quyết định một lần. Developer
dùng thứ tự/dependency này để triển khai toàn feature. Không có cột status; muốn biết trạng
thái hiện tại thì đọc đúng task file.

| id | title | depends_on |
|---|---|---|
| 01 | <tiêu đề task ngắn gọn> | — |
| 02 | <tiêu đề task ngắn gọn> | 01 |
