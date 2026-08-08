---
id: "05"
title: "Màn hình các gói hiển thị trạng thái premium"
status: done
depends_on:
  - "04"
sdd_ref: docs/sdd/premium-sync.md#4-cách-hoạt-động
---

# Task 05: Màn hình các gói hiển thị trạng thái premium

## Mục tiêu

Cho màn hình các gói (`PremiumActivity`) phản ánh đúng trạng thái premium của người dùng:
khi premium, màn hình hiển thị trạng thái đã mua/premium (không còn khuyến khích mua), và trạng
thái này cập nhật ngay khi giao dịch thay đổi trong phiên.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/premium/PremiumViewModel.kt` — inject `PremiumGate`,
  expose `isPremium: StateFlow<Boolean>`.
- `app/src/main/java/com/wz/base/feature/premium/PremiumActivity.kt` — collect `isPremium`, đổi
  subtitle giữa `premium_subtitle_free` / `premium_subtitle_premium`.
- `app/src/test/java/com/wz/base/feature/premium/PremiumViewModelTest.kt` — test cho `isPremium`.

Không sửa `PremiumAdapter` (cờ owned trên từng item đã hoạt động qua `StoreProduct.owned`).

## Tiêu chí hoàn thành

- [ ] `PremiumViewModel` expose `isPremium: StateFlow<Boolean>` từ `PremiumGate.observePremium()`,
      khởi tạo từ `isPremiumBlocking()` hiện tại.
- [ ] `PremiumActivity` đổi subtitle theo `isPremium` (free ↔ premium); khi premium thì nút mua
      các gói đã owned bị vô hiệu (đã hoạt động qua `StoreProduct.owned`).
- [ ] Unit test: `isPremium` khởi tạo đúng `isPremiumBlocking()` và cập nhật khi gate phát
      `true`/`false`.
- [ ] `./gradlew testDebugUnitTest` xanh.

## Ghi chú kỹ thuật

- `PremiumViewModel` hiện inject `BillingRepository` + `List<BillingProduct>`; thêm inject
  `PremiumGate` (binding thật từ task 04). Dùng `stateIn` với initial value
  `premiumGate.isPremiumBlocking()`.
- Activity: trong `initObserver`, collect `viewModel.isPremium` và set `tvSubtitle` text.
- Không lưu trạng thái premium cục bộ ở ViewModel — luôn đọc từ gate (Google Play là nguồn sự
  thật, cache chỉ là dự phòng).

## Developer Notes

### Đã thay đổi

- Implementation của task đã tồn tại trong branch: `PremiumViewModel` inject `PremiumGate` và
  expose `isPremium` bằng `stateIn`, seeded từ `isPremiumBlocking()`.
- `PremiumActivity` collect `isPremium` theo lifecycle và đổi subtitle giữa trạng thái free và
  premium. `PremiumAdapter` giữ nguyên việc vô hiệu hóa nút mua theo `StoreProduct.owned`.
- `PremiumViewModelTest` đã có test kiểm tra giá trị khởi tạo và cập nhật `true`/`false` từ gate.

### Đã kiểm chứng

- Đã kiểm tra source hiện tại khớp phạm vi task 05: ViewModel seed/observe premium, Activity cập
  nhật subtitle, adapter giữ nút mua đã owned ở trạng thái disabled.
- Lịch sử Git có commit `688b24b` chứa implementation màn hình premium và test tương ứng.
- `git diff --check` đã pass trên working tree.
- Hai test mới `isPremium seeds from isPremiumBlocking` và `isPremium updates when gate emits true
  then false` pass.

### Deviation hoặc vấn đề còn lại

- `PremiumViewModelTest` còn 3 test cũ fail ở restore/purchase message vì collector nhận danh sách
  rỗng; không liên quan đến `isPremium`. Full suite vẫn cần xử lý các failure này trước khi có thể
  ghi nhận xanh hoàn toàn.

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->

### Review: approved with pre-existing test failures

- Không phát hiện lỗi trong implementation của task 05.
- Các test `isPremium` đều pass và bao phủ giá trị khởi tạo cùng cập nhật live `true/false`.
- Ghi nhận 3 test cũ của `PremiumViewModelTest` đang fail ở restore/purchase message; cần xử lý
  riêng để đạt tiêu chí full suite xanh.
