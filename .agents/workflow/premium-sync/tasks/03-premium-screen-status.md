---
id: "03"
title: "Màn hình các gói hiển thị trạng thái premium"
status: draft
depends_on:
  - "02"
sdd_ref: docs/sdd/premium-sync.md#4-cách-hoạt-động
---

# Task 03: Màn hình các gói hiển thị trạng thái premium

## Mục tiêu

Cho màn hình các gói (`PremiumActivity`) phản ánh đúng trạng thái premium của người dùng:
khi premium, màn hình hiển thị trạng thái đã mua/premium (không còn khuyến khích mua), và trạng
thái này cập nhật ngay khi giao dịch thay đổi trong phiên (mua xong, restore).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/premium/PremiumViewModel.kt` — expose `isPremium`.
- `app/src/main/java/com/wz/base/feature/premium/PremiumActivity.kt` — hiển thị trạng thái premium
  (chuyển subtitle giữa `premium_subtitle_free`/`premium_subtitle_premium`, có thể ẩn nút Buy/Buy-all).
- `app/src/main/res/values/strings.xml` — thêm string nếu cần (đã có `premium_subtitle_premium`).
- `app/src/test/java/com/wz/base/feature/premium/PremiumViewModelTest.kt` — test cho `isPremium`.

Không sửa `PremiumAdapter` trừ khi cần thiết (cờ owned trên từng item đã có).

## Tiêu chí hoàn thành

- [ ] `PremiumViewModel` expose `isPremium: StateFlow<Boolean>` phản ánh `PremiumGate.observePremium()`,
      khởi tạo từ `isPremiumBlocking()` hiện tại.
- [ ] `PremiumActivity` đổi subtitle theo `isPremium` (free ↔ premium); khi premium thì nút mua các
      gói đã owned bị vô hiệu (đã hoạt động qua `StoreProduct.owned`).
- [ ] Unit test: `isPremium` cập nhật khi gate phát `true`/`false`; khởi tạo đúng giá trị hiện tại.
- [ ] `./gradlew testDebugUnitTest` xanh.

## Ghi chú kỹ thuật

- `PremiumViewModel` hiện inject `BillingRepository` + `List<BillingProduct>`; thêm inject
  `PremiumGate` (binding thật từ task 02). Dùng `viewModelScope` + `stateIn` với initial value
  `premiumGate.isPremiumBlocking()`.
- Activity: trong `initObserver`, collect `viewModel.isPremium` và set `tvSubtitle` text.
- Không lưu trạng thái premium cục bộ — luôn đọc từ gate (Google Play là nguồn sự thật).

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
