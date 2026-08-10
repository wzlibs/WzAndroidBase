---
status: confirmed
---

# Luồng quảng cáo chi tiết cho base project

## 1. Mục đích & Bối cảnh

Đây là base project — khung dự án dùng để tạo ra các app mới. Base project cần một luồng
quảng cáo đầy đủ, thực tế, đóng vai trò ví dụ mẫu sẵn dùng: khi một nhà phát triển tạo app
mới từ base project này, họ chỉ cần thay ID quảng cáo thật vào đúng những chỗ đã có sẵn (và
chọn bật/tắt loại quảng cáo nào cần dùng), mà không phải tự thiết kế lại luồng hiển thị
quảng cáo từ đầu. Luồng quảng cáo gồm nhiều loại quảng cáo phổ biến (mở app, chuyển màn
hình, quay lại app, banner, native, có thưởng), tất cả cùng tuân theo một bộ quy tắc chung
về sự đồng ý của người dùng, khoảng cách tối thiểu giữa các lần hiện quảng cáo, và tự động
tắt khi người dùng là premium hoặc khi bị tắt từ xa.

## 2. Phạm vi

**Trong phạm vi:**

- Quảng cáo toàn màn hình lúc mở app lần đầu (splash).
- Quảng cáo toàn màn hình khi chuyển sang một số màn hình nhất định trong app (navigation).
- Quảng cáo toàn màn hình khi người dùng quay lại app sau khi đã rời sang nền (app open).
- Quảng cáo banner cố định trên màn hình chính (Home).
- Một màn hình danh sách nội dung mẫu, có quảng cáo native xen giữa danh sách, và một số
  mục nội dung bị khoá — mở khoá được bằng cách xem trọn vẹn một quảng cáo có thưởng
  (rewarded).
- Bộ quy tắc chung áp dụng cho mọi loại quảng cáo: xin đồng ý người dùng (GDPR), khoảng
  cách tối thiểu giữa các lần hiện quảng cáo toàn màn hình, tự động tắt quảng cáo khi
  người dùng premium hoặc khi công tắc quảng cáo từ xa đang tắt.
- Nguyên tắc "chỉ cần thay ID là chạy": khi dùng base project để tạo app mới, thay ID quảng
  cáo thật (và chọn loại nào cần dùng) là đủ để toàn bộ luồng hoạt động đúng, không cần
  chỉnh sửa lại logic hiển thị, chờ tải, hay khoảng cách giữa các quảng cáo.

**Ngoài phạm vi:**

- Dùng thêm mạng quảng cáo khác ngoài mạng quảng cáo hiện tại, hoặc dàn xếp (mediation)
  nhiều mạng.
- Nội dung thật của màn hình danh sách mẫu — đây chỉ là ví dụ tối thiểu để minh hoạ luồng
  native + rewarded; nội dung thật do từng app tự thiết kế khi phát triển tiếp từ base.
  project.
- Bất kỳ nền kinh tế ảo nào (điểm, xu...) — mở khoá ở đây là nhị phân (đã mở khoá / chưa),
  không có khái niệm số dư hay tích luỹ.
- Kiểm chứng phía máy chủ cho hành vi xem quảng cáo (chống gian lận).

## 3. Vai trò & Định nghĩa

| Thuật ngữ | Ý nghĩa |
|---|---|
| Nhà phát triển | Người dùng base project này để tạo ra một app mới, thay các ID quảng cáo mẫu bằng ID thật của app mình. |
| Người dùng | Người dùng cuối của app được tạo ra từ base project. |
| Quảng cáo mở app (Splash) | Quảng cáo toàn màn hình có thể hiện khi app vừa khởi động lần đầu, trước khi vào màn hình chính. |
| Quảng cáo chuyển màn hình (Navigation) | Quảng cáo toàn màn hình có thể hiện khi người dùng chuyển sang một số màn hình nhất định trong app. |
| Quảng cáo quay lại app (App Open) | Quảng cáo toàn màn hình có thể hiện khi người dùng quay lại app sau khi đã rời sang nền (mở app khác, khoá máy...). |
| Banner | Quảng cáo dạng dải nhỏ, hiển thị cố định trên một phần màn hình trong khi người dùng vẫn thao tác bình thường với phần còn lại. |
| Native | Quảng cáo được trình bày lồng vào giữa danh sách nội dung, giao diện gần giống các mục nội dung xung quanh. |
| Quảng cáo có thưởng (Rewarded) | Quảng cáo người dùng chủ động chọn xem hết để đổi lấy một quyền lợi cụ thể — ở đây là mở khoá một mục nội dung. |
| Mục khoá | Một mục trong danh sách nội dung mẫu, mặc định người dùng chưa xem được cho tới khi mở khoá bằng quảng cáo có thưởng. |
| Đồng ý người dùng | Sự cho phép mà người dùng ở khu vực yêu cầu (ví dụ Châu Âu) phải cấp trước khi app được hiện bất kỳ quảng cáo nào. |
| Cho phép quảng cáo | Trạng thái tổng hợp xác định quảng cáo có được phép tải/hiện hay không tại một thời điểm, dựa trên người dùng có phải premium không và công tắc quảng cáo từ xa có đang bật không. |
| Khoảng cách tối thiểu | Thời gian tối thiểu phải chờ giữa hai lần hiện quảng cáo toàn màn hình liên tiếp (dù cùng loại hay khác loại), để tránh làm phiền người dùng. |

## 4. Cách hoạt động

1. Khi app khởi động lần đầu, hệ thống xin đồng ý người dùng nếu khu vực của họ yêu cầu,
   rồi tải trước quảng cáo mở app và quảng cáo chuyển màn hình. Splash chờ tối thiểu 5 giây;
   từ giây thứ 5 đến giây thứ 8, nếu quảng cáo mở app đã sẵn sàng thì hiện nó trước khi vào
   màn hình chính; nếu tới giây thứ 8 vẫn chưa sẵn sàng, app vào thẳng màn hình chính, không
   chờ thêm.
2. Trong lúc dùng app, mỗi khi người dùng chuyển sang một màn hình được đánh dấu là có
   quảng cáo, hệ thống hiện quảng cáo chuyển màn hình nếu đã sẵn sàng và đủ khoảng cách tối
   thiểu; nếu không, người dùng được chuyển màn hình ngay lập tức, không phải chờ.
3. Khi người dùng rời app sang nền (mở app khác, khoá máy...) rồi quay lại, hệ thống hiện
   quảng cáo quay lại app nếu đã sẵn sàng và đủ khoảng cách tối thiểu kể từ quảng cáo toàn
   màn hình gần nhất. Quảng cáo này không hiện ở lần mở app đầu tiên (cold start) — trường
   hợp đó đã được quảng cáo mở app ở bước 1 xử lý.
4. Màn hình chính (Home) luôn có một banner quảng cáo cố định, không che hay ảnh hưởng thao
   tác của người dùng với phần còn lại của màn hình.
5. Từ Home, người dùng vào được một màn hình danh sách nội dung mẫu. Trong danh sách, quảng
   cáo native được xen vào giữa các mục nội dung sau một khoảng đều đặn. Một số mục nội dung
   mặc định ở trạng thái khoá. Khi người dùng chọn một mục khoá, app hiện quảng cáo có
   thưởng; nếu người dùng xem trọn vẹn quảng cáo, mục đó được mở khoá và giữ nguyên trạng
   thái mở khoá cho các lần vào lại sau này. Nếu người dùng thoát quảng cáo giữa chừng, hoặc
   quảng cáo không tải được, mục vẫn giữ nguyên trạng thái khoá và người dùng có thể thử
   lại.
6. Xuyên suốt mọi luồng trên, trước khi tải hoặc hiện bất kỳ quảng cáo nào, hệ thống luôn
   kiểm tra: người dùng có đang là premium không, và công tắc quảng cáo từ xa có đang bật
   không. Khi người dùng là premium, toàn bộ quảng cáo (mở app, chuyển màn hình, quay lại
   app, banner, native) đều tắt, và mọi mục nội dung trong danh sách mẫu được coi như đã mở
   khoá sẵn — người dùng premium không cần xem quảng cáo có thưởng để mở khoá.
7. Khi một nhà phát triển dùng base project để tạo app mới, toàn bộ luồng ở trên đã hoạt
   động sẵn với ID quảng cáo thử nghiệm cho từng loại. Việc cần làm chỉ là thay các ID quảng
   cáo thử nghiệm bằng ID quảng cáo thật của app mới, và tắt những loại quảng cáo không cần
   dùng — không cần chỉnh sửa lại logic hiển thị, logic chờ đồng ý người dùng, hay logic
   khoảng cách giữa các quảng cáo.

## 5. Quy tắc nghiệp vụ

| Quy tắc | Lý do tồn tại |
|---|---|
| Không loại quảng cáo nào được tải hoặc hiện trước khi người dùng đã được xin đồng ý (ở khu vực yêu cầu) hoặc đã xác định không cần xin. | Tuân thủ quy định GDPR/UMP. |
| Mọi quảng cáo toàn màn hình (mở app, chuyển màn hình, quay lại app) phải chờ đủ khoảng cách tối thiểu kể từ lần hiện quảng cáo toàn màn hình gần nhất, dù cùng loại hay khác loại. | Tránh làm phiền người dùng bằng quảng cáo dồn dập. |
| Quảng cáo toàn màn hình chỉ hiện khi đã sẵn sàng; nếu chưa sẵn sàng, hành động của người dùng (mở app, chuyển màn hình, quay lại app) vẫn tiếp tục ngay, không bị chặn lại để chờ quảng cáo. | Không để lý do kỹ thuật quảng cáo làm chậm hoặc chặn trải nghiệm người dùng. |
| Quảng cáo quay lại app chỉ hiện khi người dùng quay lại từ nền, không hiện ở lần mở app đầu tiên. | Tránh hiện trùng với quảng cáo mở app ở màn hình chờ. |
| Không loại quảng cáo nào được tải hoặc hiện khi người dùng đang premium, hoặc khi công tắc quảng cáo từ xa đang tắt. | Tôn trọng đặc quyền premium và cho phép tắt khẩn cấp toàn bộ quảng cáo từ xa khi cần. |
| Một mục nội dung chỉ chuyển từ khoá sang mở khoá sau khi người dùng xem trọn vẹn quảng cáo có thưởng cho đúng mục đó; nếu quảng cáo không tải được hoặc bị đóng giữa chừng, mục vẫn giữ khoá. | Đảm bảo quyền lợi mở khoá gắn với hành động xem quảng cáo thật, không phát nhầm khi người dùng chưa hoàn tất. |
| Mục nội dung đã mở khoá thì giữ nguyên trạng thái mở khoá ở các lần vào lại sau, không bị khoá lại. | Người dùng không mất quyền lợi đã đổi được bằng công sức xem quảng cáo. |
| Quảng cáo native chỉ xen giữa danh sách nội dung, không thay thế hay che khuất mục nội dung thật. | Giữ trải nghiệm duyệt danh sách rõ ràng, không gây nhầm lẫn quảng cáo với nội dung. |
| Khi người dùng là premium, mọi mục nội dung trong danh sách mẫu được coi như đã mở khoá, không cần xem quảng cáo có thưởng. | Nhất quán với nguyên tắc premium loại bỏ hoàn toàn sự phụ thuộc vào quảng cáo. |
| Khi tạo app mới từ base project, thay ID quảng cáo thật cho từng loại quảng cáo (và chọn bật/tắt loại nào cần dùng) là đủ để toàn bộ luồng quảng cáo hoạt động đúng, không cần dựng lại logic hiển thị/chờ/khoảng cách. | Mục tiêu cốt lõi của base project: giảm tối đa thao tác cần làm khi khởi tạo app mới. |

## 6. Kịch bản chính

**Kịch bản: Mở app lần đầu, quảng cáo mở app sẵn sàng đúng lúc**
- Given người dùng vừa cài app và mở lần đầu, ở khu vực không yêu cầu xin đồng ý
- When quảng cáo mở app tải xong trong khoảng 5-8 giây kể từ lúc mở app
- Then quảng cáo mở app được hiện, và người dùng vào màn hình chính ngay sau khi đóng quảng cáo

**Kịch bản: Mở app lần đầu, quảng cáo mở app không kịp tải**
- Given người dùng vừa mở app lần đầu
- When đến giây thứ 8 mà quảng cáo mở app vẫn chưa sẵn sàng
- Then người dùng vào thẳng màn hình chính, không phải chờ thêm và không thấy quảng cáo

**Kịch bản: Chuyển màn hình có quảng cáo, quảng cáo sẵn sàng**
- Given người dùng đang ở một màn hình có bật quảng cáo chuyển màn hình, quảng cáo đã tải xong và đủ khoảng cách tối thiểu
- When người dùng thực hiện hành động chuyển sang màn hình đó
- Then quảng cáo chuyển màn hình được hiện trước, sau đó người dùng được chuyển màn hình

**Kịch bản: Chuyển màn hình có quảng cáo, quảng cáo chưa sẵn sàng**
- Given quảng cáo chuyển màn hình chưa tải xong hoặc chưa đủ khoảng cách tối thiểu
- When người dùng thực hiện hành động chuyển màn hình
- Then người dùng được chuyển màn hình ngay, không thấy quảng cáo và không phải chờ

**Kịch bản: Quay lại app từ nền**
- Given người dùng đang dùng app, rời sang app khác hoặc khoá máy, rồi quay lại app, và quảng cáo quay lại app đã sẵn sàng và đủ khoảng cách tối thiểu
- When người dùng quay lại app
- Then quảng cáo quay lại app được hiện trước khi người dùng thấy lại nội dung app

**Kịch bản: Mở app lần đầu thì không có quảng cáo quay lại app**
- Given người dùng mở app lần đầu tiên (cold start)
- When quá trình khởi động app diễn ra
- Then chỉ luồng quảng cáo mở app (splash) có thể hiện; quảng cáo quay lại app không được kích hoạt cho lần mở này

**Kịch bản: Xem danh sách nội dung mẫu**
- Given người dùng vào màn hình danh sách nội dung mẫu, không phải premium, quảng cáo đang được phép hiện
- When người dùng cuộn qua danh sách
- Then quảng cáo native xuất hiện xen giữa các mục nội dung theo khoảng đều đặn, và một số mục nội dung hiển thị ở trạng thái khoá

**Kịch bản: Mở khoá một mục nội dung bằng quảng cáo có thưởng**
- Given người dùng chọn một mục nội dung đang khoá
- When người dùng xem trọn vẹn quảng cáo có thưởng được hiện ra
- Then mục nội dung đó chuyển sang trạng thái mở khoá và giữ nguyên trạng thái này ở các lần vào lại sau

**Kịch bản: Thoát quảng cáo có thưởng giữa chừng**
- Given người dùng chọn một mục nội dung đang khoá và quảng cáo có thưởng bắt đầu hiện
- When người dùng thoát khỏi quảng cáo trước khi xem hết
- Then mục nội dung vẫn giữ trạng thái khoá, và người dùng có thể thử mở khoá lại

**Kịch bản: Người dùng premium không thấy quảng cáo nào**
- Given người dùng đang ở trạng thái premium
- When người dùng dùng app (mở app, chuyển màn hình, quay lại app, vào Home, vào danh sách nội dung mẫu)
- Then không có bất kỳ quảng cáo nào được hiện, và mọi mục nội dung trong danh sách mẫu hiển thị như đã mở khoá

**Kịch bản: Công tắc quảng cáo từ xa đang tắt**
- Given công tắc quảng cáo từ xa đang ở trạng thái tắt, người dùng không phải premium
- When người dùng dùng app ở bất kỳ luồng quảng cáo nào nêu trên
- Then không có quảng cáo nào được tải hoặc hiện, giống như trải nghiệm của người dùng premium về mặt quảng cáo

## 7. Câu hỏi còn mở / Giới hạn đã biết

- Khi công tắc quảng cáo từ xa đang tắt (không phải do premium), các mục nội dung đang khoá
  trong danh sách mẫu xử lý ra sao — vẫn giữ khoá và không xem được cho tới khi quảng cáo
  được bật lại, hay được coi như premium (tự mở khoá)? Tài liệu này tạm coi hành vi giống
  với người dùng premium (xem Kịch bản "Công tắc quảng cáo từ xa đang tắt"); cần người dùng
  xác nhận lại nếu muốn hành vi khác.
- Nội dung cụ thể, số lượng mục, và tỉ lệ mục khoá/mở trong màn hình danh sách mẫu không
  được chốt trong tài liệu này — đây chỉ là ví dụ tối thiểu để minh hoạ luồng.
- Việc mở khoá được lưu vĩnh viễn trên thiết bị đó (không mất khi thoát app), tương tự cách
  lưu trạng thái premium đã lưu trên thiết bị ở luồng premium.

## 8. Change Log

| Ngày | Thay đổi |
|---|---|
| 2026-08-10 | Tạo SDD cho luồng quảng cáo chi tiết: hệ thống hoá luồng quảng cáo mở app + chuyển màn hình đã có, bổ sung quảng cáo quay lại app, banner trên Home, và màn hình danh sách nội dung mẫu kết hợp native + mở khoá bằng quảng cáo có thưởng. |

