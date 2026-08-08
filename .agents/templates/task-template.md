<!--
Copy file này thành .agents/workflow/<feature-slug>/tasks/<id>-<slug>.md rồi điền nội dung.

Frontmatter dưới đây là nguồn sự thật duy nhất cho trạng thái của task này. Không file nào
khác, kể cả plan.md, được phép nhân bản nó. Xem docs/workflow.md để biết máy trạng thái,
quy tắc sở hữu file, và mục "Trách nhiệm từng mục trong Task" (định nghĩa đầy đủ của từng
mục dưới đây, quy ước `**Bắt buộc:**`, và cách xử lý baseline failure khi verify).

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

Outcome/behavior ở mức cao: sau task này, hệ thống có thêm khả năng gì? Không phải cách
triển khai — nêu tên component nếu cần để xác định phạm vi, không nêu constructor/method
signature, framework/operator, hay DI annotation.

## Phạm vi thay đổi

Những file/khu vực dự kiến sẽ thay đổi. Nêu rõ phần nào cố ý để task sau, phần nào
explicitly out-of-scope. Đây là ranh giới cho developer và cũng là căn cứ để reviewer kiểm
tra phạm vi; thay đổi ngoài phạm vi này không nên nằm trong commit của task.

## Tiêu chí hoàn thành

Behavior/result quan sát và kiểm chứng được, có automated test, không tạo regression mới —
không phải bước triển khai.

- [ ] <Điều kiện cụ thể, có thể kiểm chứng>
- [ ] <Điều kiện cụ thể, có thể kiểm chứng>

## Verification

Lệnh test/lint/build dự kiến để xác nhận task này. Không dùng làm acceptance criterion
nghiệp vụ — đó là việc của "Tiêu chí hoàn thành".

- <lệnh dự kiến, vd. `./gradlew testDebugUnitTest`>

## Ghi chú kỹ thuật

Toàn bộ technical planning: class/interface, method/API contract, dependency, DI,
coroutine/Flow, architecture decision, implementation constraint, cách test phù hợp, lưu ý
integration với task trước/sau. Đánh dấu `**Bắt buộc:**` trước phần developer phải tuân
theo (thường vì task khác phụ thuộc vào đúng API/contract đó); phần còn lại là đề xuất,
developer được phép chọn cách khác nếu vẫn đạt Mục tiêu và Tiêu chí hoàn thành.

## Developer Notes

<!-- Để trống bởi architect. Developer điền khi nộp để review, theo đúng 3 mục con dưới
đây — mô tả thực tế đã implement, không copy lại toàn bộ nội dung các mục phía trên. -->

### Đã thay đổi

### Đã kiểm chứng

### Deviation / vấn đề còn lại (nếu có)

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
