# Đồng bộ trạng thái Premium cho người dùng

## 1. Mục đích & Bối cảnh

App bán các gói trong cửa hàng thông qua Google Play Billing (ví dụ gói premium theo tháng, gói trọn đời). Người dùng có thể mua gói bất kỳ lúc nào. Chức năng này đảm bảo rằng mỗi khi người dùng vào app, hệ thống kiểm tra với Google Play xem người dùng đang sở hữu gói nào, từ đó xác định đúng trạng thái premium của họ và áp dụng nó (ẩn quảng cáo, hiển thị trạng thái đã mua). Nó giữ cho trạng thái premium luôn khớp với thực tế giao dịch, kể cả khi người dùng mua mới, khôi phục giao dịch, hay gói hết hiệu lực.

## 2. Phạm vi

**Trong phạm vi:**

- Khi vào app: kết nối dịch vụ thanh toán, lấy danh sách gói đang bán và các gói người dùng đã mua còn hiệu lực.
- Xác định người dùng có premium hay không dựa trên các gói họ đang sở hữu.
- Cập nhật trạng thái premium ngay khi có thay đổi giao dịch trong phiên (mua thành công, hủy, khôi phục, gói hết hạn).
- Áp dụng premium: không hiển thị quảng cáo; màn hình các gói hiển thị gói đã mua và trạng thái premium.

**Ngoài phạm vi:**

- Quyết định gói nào được tính là gói premium — là logic nghiệp vụ riêng của từng app.
- Kiểm chứng giao dịch phía server (server-side validation, chống gian lận, xử lý hoàn tiền).
- Các kênh mua ngoài Google Play.

## 3. Vai trò & Định nghĩa

| Thuật ngữ | Ý nghĩa |
|---|---|
| Gói (product) | Một mặt hàng có thể mua trong cửa hàng của app, ví dụ gói premium theo tháng, gói trọn đời, hoặc gói xu/coin tiêu dùng. |
| Gói đã mua còn hiệu lực (owned) | Gói mà người dùng đã mua và vẫn còn quyền sử dụng (chưa hết hạn, chưa bị hủy). |
| Premium | Trạng thái đặc quyền của người dùng khi sở hữu ít nhất một gói mà app coi là gói premium và gói đó còn hiệu lực. |
| Khôi phục giao dịch (restore) | Hành động người dùng lấy lại các gói đã mua, thường dùng khi cài lại app hoặc đổi thiết bị. |

## 4. Cách hoạt động

Khi người dùng mở app, hệ thống kết nối với Google Play và lấy về hai loại thông tin cùng lúc: danh sách các gói đang được bán (kèm giá hiện tại) và danh sách các gói người dùng đã mua còn hiệu lực. Từ đó, mỗi gói trong cửa hàng được đánh dấu là đã sở hữu hay chưa, và hệ thống xác định người dùng có premium hay không.

Trạng thái premium không chỉ được xác định một lần lúc vào app: trong suốt phiên làm việc, nếu có bất kỳ thay đổi nào về giao dịch (người dùng mua thành công, hủy giao dịch, khôi phục giao dịch, hoặc một gói hết hiệu lực), trạng thái premium được cập nhật ngay lập tức để phản ánh tình trạng mới nhất.

Khi người dùng là premium, app không hiển thị quảng cáo và màn hình các gói cho thấy người dùng đã mua. Người dùng cũng có thể chủ động khôi phục giao dịch từ màn hình các gói khi cần.

## 5. Quy tắc nghiệp vụ

| Quy tắc | Lý do tồn tại |
|---|---|
| Người dùng premium là người sở hữu ít nhất một gói mà app cấu hình là gói premium và gói đó còn hiệu lực. | Tránh tặng đặc quyền khi gói đã hết hạn hoặc không thuộc nhóm premium. |
| Trạng thái premium phải xuất phát từ dữ liệu Google Play, không phải từ trạng thái lưu cục bộ. | Google Play là nguồn sự thật cho giao dịch; dữ liệu lưu cục bộ có thể cũ hoặc sai. |
| Trạng thái premium được xác định lại ngay khi có thay đổi giao dịch trong phiên. | Tránh giữ người dùng ở trạng thái sai sau khi mua, hủy hoặc hết hạn. |
| Gói nào được tính là premium do từng app cấu hình, không phải quy tắc cố định của nền tảng. | Mỗi app có danh mục gói và chính sách đặc quyền riêng. |
| Một gói không thuộc nhóm premium, dù đã mua, cũng không tạo ra quyền premium. | Ví dụ gói xu/coin là gói tiêu dùng; mua nó không đồng nghĩa với premium. |
| Người dùng chưa có kết quả query (đang kết nối hoặc kết nối thất bại) được xử lý như chưa premium, và trạng thái sẽ được cập nhật khi có kết quả. | Người dùng không phải chờ đợi để sử dụng app; kết quả sẽ đến khi query hoàn tất. |

## 6. Kịch bản chính

**Kịch bản: Vào app với gói premium đã mua**
- Given người dùng đã mua gói premium và gói còn hiệu lực
- When người dùng mở app
- Then người dùng được xác định là premium, không thấy quảng cáo, và màn hình gói hiển thị trạng thái đã mua

**Kịch bản: Vào app khi chưa mua gói nào**
- Given người dùng chưa mua gói nào
- When người dùng mở app
- Then người dùng không phải premium và vẫn thấy quảng cáo

**Kịch bản: Mua gói premium thành công trong phiên**
- Given người dùng chưa premium và đang ở trong app
- When giao dịch mua gói premium hoàn tất
- Then trạng thái premium được cập nhật ngay, quảng cáo dừng hiển thị và gói được đánh dấu đã sở hữu

**Kịch bản: Mua gói tiêu dùng không thuộc nhóm premium**
- Given người dùng mua một gói tiêu dùng không phải premium
- When hệ thống cập nhật giao dịch
- Then gói được đánh dấu đã sở hữu nhưng người dùng không trở thành premium

**Kịch bản: Khôi phục giao dịch sau khi cài lại app**
- Given người dùng cài lại app hoặc đổi thiết bị và đã mua gói trước đó
- When người dùng thực hiện khôi phục giao dịch
- Then các gói hợp lệ được lấy lại và trạng thái premium được xác định lại

**Kịch bản: Gói premium hết hiệu lực**
- Given người dùng từng là premium
- When gói premium hết hạn hoặc bị hủy
- Then người dùng không còn premium và quảng cáo được hiển thị trở lại

## 7. Câu hỏi còn mở / Giới hạn đã biết

- Danh sách cụ thể các gói premium không được chốt trong tài liệu này; do từng app cấu hình.
- Chưa có kiểm chứng giao dịch phía server; quyết định hiện dựa trên dữ liệu Google Play trên thiết bị. Nếu sau này cần chống gian lận hoặc xử lý hoàn tiền, cần bổ sung lớp kiểm chứng này.

## 8. Change Log

| Ngày | Thay đổi |
|---|---|
| 2026-08-07 | Tạo SDD cho tính năng đồng bộ trạng thái premium khi vào app. |
