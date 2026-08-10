---
status: draft
---

<!--
Copy file này thành docs/sdd/<feature-slug>.md rồi điền nội dung.

SDD (tài liệu đặc tả nghiệp vụ) mô tả một hành vi sản phẩm hoạt động như thế nào và vì
sao. Tài liệu này dành cho Product, BA, Tester, Developer và cả người mới vào dự án. Nó
phải đọc hiểu được mà không cần nền tảng kỹ thuật.

SDD KHÔNG BAO GIỜ được chứa:
  - chi tiết database/schema, tên bảng hay tên trường
  - tên class, function, module, hay biến
  - API endpoint, cấu trúc request/response
  - đường dẫn file hay cấu trúc thư mục
  - danh sách task, các bước triển khai, hay ước lượng thời gian

Nếu bạn thấy mình đang viết bất kỳ điều nào ở trên, nội dung đó thuộc về Plan hoặc Task
file, xem templates/plan-template.md và templates/task-template.md.

Xoá khối comment này sau khi viết xong SDD.
-->

# <Tên tính năng / Nghiệp vụ>

## 1. Mục đích & Bối cảnh

Chức năng này giải quyết vấn đề gì, cho ai, và vì sao nó quan trọng? Viết 2-4 câu. Một
người đọc chưa có ngữ cảnh trước đó vẫn phải hiểu được lý do chức năng này tồn tại chỉ qua
mục này.

## 2. Phạm vi

**Trong phạm vi:** những gì chức năng này bao gồm.

**Ngoài phạm vi:** những gì nó không bao gồm; nếu hữu ích, nêu rõ phần đó thuộc về đâu.

## 3. Vai trò & Định nghĩa

| Thuật ngữ | Ý nghĩa |
|---|---|
| <Vai trò hoặc thuật ngữ> | <Định nghĩa bằng ngôn ngữ thường> |

Liệt kê mọi vai trò nghiệp vụ và thuật ngữ chuyên ngành mà người đọc cần biết trước khi
đọc mục 4.

## 4. Cách hoạt động

Mô tả luồng nghiệp vụ từ đầu đến cuối bằng ngôn ngữ thường, như đang giải thích cho một
đồng nghiệp mới trên bảng trắng. Dùng các bước đánh số hoặc đoạn văn ngắn. Mô tả *chuyện
gì xảy ra và theo thứ tự nào*, không mô tả cách cài đặt kỹ thuật.

## 5. Quy tắc nghiệp vụ

| Quy tắc | Lý do tồn tại |
|---|---|
| <Quy tắc được phát biểu như một ràng buộc bằng ngôn ngữ thường> | <Lý do nghiệp vụ khiến quy tắc này tồn tại> |

Mỗi dòng phải đúng độc lập và có thể kiểm chứng. Một quy tắc không thể kiểm chứng bằng
cách quan sát hành vi thì không thuộc mục này.

## 6. Kịch bản chính

Viết các kịch bản quan trọng nhất, bao gồm các trường hợp biên đáng chú ý, dưới dạng
Given/When/Then để có thể kiểm thử trực tiếp.

**Kịch bản: <tên>**
- Given <điều kiện ban đầu>
- When <hành động xảy ra>
- Then <kết quả mong đợi>

Lặp lại cho mỗi kịch bản ảnh hưởng đáng kể đến hành vi.

## 7. Câu hỏi còn mở / Giới hạn đã biết

Bất cứ điều gì cố ý chưa giải quyết, hoặc một khoảng trống đã biết trong hành vi hiện tại.
Xoá mục này nếu thực sự không có gì cần ghi chú.

## 8. Change Log

Chỉ ghi lại thay đổi về **hành vi/đặc tả nghiệp vụ**; không ghi lịch sử triển khai
(không ghi "refactor X", không ghi "sửa bug ở Y"; những việc đó thuộc về Git history).

| Ngày | Thay đổi |
|---|---|
| YYYY-MM-DD | <Điều gì thay đổi về hành vi nghiệp vụ, trong 1 dòng> |
