---
id: "03"
title: "CachedPremiumGate: ghép nguồn Google Play + cache"
status: pending
depends_on:
  - "01"
  - "02"
sdd_ref: docs/sdd/premium-sync.md#4-cách-hoạt-động
---

# Task 03: CachedPremiumGate: ghép nguồn Google Play + cache

## Mục tiêu

Tạo `CachedPremiumGate : PremiumGate` — nơi tổng hợp trạng thái premium hiệu lực cho toàn app:
khởi tạo từ giá trị đã lưu trên thiết bị (áp dụng ngay khi vào app), rồi lắng nghe nguồn sự
thật Google Play (`BillingPremiumProvider`) và ghi lại mỗi khi có kết quả mới. Nguồn chưa có
kết quả (`null`) → giữ giá trị đang có (cache).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/billing/CachedPremiumGate.kt` — file mới.
- `app/src/main/java/com/wz/base/core/billing/di/BillingModule.kt` — bind `PremiumGate` →
  `CachedPremiumGate` (nếu muốn test DI sớm), hoặc để task 04.
- `app/src/test/java/com/wz/base/core/billing/CachedPremiumGateTest.kt` — file mới.

Không sửa `AppModule.provideAdServeGate` (task 04), không sửa màn hình (task 05).

## Tiêu chí hoàn thành

- [ ] `CachedPremiumGate : PremiumGate` (constructor nhận `BillingPremiumProvider`,
      `PremiumCacheStore`, `@ApplicationScope scope`):
  - `observePremium(): Flow<Boolean>` phát ra `StateFlow<Boolean>` nội bộ.
  - `isPremiumBlocking(): Boolean` trả `.value` của `StateFlow` đó (đồng bộ, không treo).
- [ ] Khởi tạo: đọc cache (`PremiumCacheStore.read()`) làm giá trị ban đầu, mặc định `false` nếu
      cache `null` — "chưa có kết quả query và chưa từng lưu → chưa premium".
- [ ] Lắng nghe `provider.premium` (Flow<Boolean?>): mỗi lần nhận giá trị **khác `null`**,
  cập nhật `StateFlow` + ghi vào `PremiumCacheStore.write(value)` ("kết quả mới ghi đè cache").
- [ ] Khi `provider.premium` phát `null` (chưa có kết quả), giữ nguyên giá trị hiện tại, không
      ghi cache ("không đồng bộ được → giữ giá trị đã lưu").
- [ ] Unit test cover (dùng fake provider là `StateFlow<Boolean?>` + fake cache):
  - cache trả `true` → gate khởi tạo `isPremiumBlocking() == true`.
  - cache trả `null` → gate khởi tạo `false`.
  - provider phát `true` → gate chuyển `true` và cache được ghi `true`.
  - provider phát `null` → trạng thái không đổi, cache không bị ghi.
  - provider phát `false` sau khi cache `true` → gate chuyển `false` và cache ghi đè `false`.
- [ ] `./gradlew testDebugUnitTest` xanh.

## Ghi chú kỹ thuật

- Đây là **gate duy nhất** mà ads và màn hình đọc; mọi thay đổi trạng thái trong phiên (mua,
  hủy, restore, hết hạn) đi qua `BillingPremiumProvider` → gate → cache.
- `stateIn`/`filterNotNull` để chỉ phản ứng với kết quả đã xác định; dùng `distinctUntilChanged`
  tránh ghi cache thừa nếu cần.
- Nếu DI binding được làm luôn trong task này thì `@Binds` `PremiumGate` → `CachedPremiumGate`
  trong `BillingModule`; nếu để task 04 thì constructor không cần `@Inject` riêng. Theo thứ tự
  đã đặt (task 04 lo DI), nên để binding ở task 04.

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
