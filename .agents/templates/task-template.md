<!--
Copy file này thành .agents/workflow/<feature-slug>/tasks/<id>-<slug>.md rồi điền nội dung.

Frontmatter dưới đây là nguồn sự thật duy nhất cho trạng thái của task này. Không file nào
khác, kể cả plan.md, được phép nhân bản nó. Xem docs/workflow.md để biết máy trạng thái và
quy tắc sở hữu file.

Xoá khối comment này sau khi viết xong task.
-->

---
id: "01"
title: <Tiêu đề task ngắn gọn>
status: pending
depends_on: []
sdd_ref: docs/sdd/<feature-slug>.md#<section-lien-quan>
---

# Task 01: <Tiêu đề task ngắn gọn>

## Mục tiêu

Task này đạt được điều gì, trong 1-2 câu. Nên ánh xạ tới đúng một phần cụ thể trong phạm
vi kỹ thuật của plan.

## Phạm vi thay đổi

Những file/khu vực dự kiến sẽ thay đổi. Đây là ranh giới cho developer và cũng là căn cứ
để reviewer kiểm tra phạm vi; thay đổi ngoài phạm vi này không nên nằm trong commit của
task.

## Tiêu chí hoàn thành

- [ ] <Điều kiện cụ thể, có thể kiểm chứng>
- [ ] <Điều kiện cụ thể, có thể kiểm chứng>

## Ghi chú kỹ thuật

Bất cứ điều gì architect đã biết sẵn để giúp developer tiết kiệm thời gian: ràng buộc,
mẫu sẵn có cần tuân theo, những thứ cần tránh.

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
