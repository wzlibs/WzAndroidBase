---
id: "01"
title: "Nguồn sự thật premium từ billing + cấu hình gói premium"
status: ready
depends_on: []
sdd_ref: docs/sdd/premium-sync.md#5-quy-tắc-nghiệp-vụ
---

# Task 01: Nguồn sự thật premium từ billing + cấu hình gói premium

## Mục tiêu

Tạo nguồn dữ liệu premium lấy từ Google Play: một provider dẫn xuất `StateFlow<Boolean?>` từ
`BillingRepository.products`, trong đó `null` = chưa có kết quả query, `true/false` = kết quả
Google Play. Đồng thời bổ sung cấu hình "gói nào được tính là premium" cho từng app.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/premium/PremiumProducts.kt` — thêm `PREMIUM_PRODUCT_IDS`.
- `app/src/main/java/com/wz/base/core/billing/BillingPremiumProvider.kt` — file mới.
- `app/src/main/java/com/wz/base/core/billing/di/PremiumProductIds.kt` — file mới (qualifier).
- `app/src/main/java/com/wz/base/core/billing/di/BillingLibraryModule.kt` — `@Provides`
  `@PremiumProductIds Set<String>` từ `PremiumProducts.PREMIUM_PRODUCT_IDS`.
- `app/src/test/java/com/wz/base/core/billing/BillingPremiumProviderTest.kt` — file mới.

Không tạo `PremiumGate` binding (task 04), không tạo cache (task 02), không sửa màn hình (task 05).

## Tiêu chí hoàn thành

- [ ] `PremiumProducts.PREMIUM_PRODUCT_IDS` chứa `premium_monthly` và `premium_lifetime`,
      không chứa `coins_pack`.
- [ ] `@PremiumProductIds` là `javax.inject.Qualifier`; `BillingLibraryModule` cấp
      `@PremiumProductIds Set<String>` trả về `PremiumProducts.PREMIUM_PRODUCT_IDS`.
- [ ] `BillingPremiumProvider.premium: StateFlow<Boolean?>`:
  - `products` rỗng → `null` (chưa có kết quả query).
  - `products` không rỗng → `true` khi tồn tại gói `owned` có `productId` nằm trong
    `@PremiumProductIds`, ngược lại `false`.
  - Dùng `stateIn(scope, SharingStarted.Eagerly, null)` với `@ApplicationScope`.
- [ ] Unit test cover: products rỗng → `null`; owned gói premium → `true`; owned chỉ gói tiêu
      dùng (coins) → `false`; sở hữu cả coins + không sở hữu gói premium → `false`.
- [ ] `./gradlew testDebugUnitTest` xanh.

## Ghi chú kỹ thuật

- Nguồn sự thật là `BillingRepository.products` (`StateFlow<List<StoreProduct>>`); `products`
  rỗng được coi là "chưa có kết quả query" vì `BillingRepositoryImpl` chỉ điền catalog sau khi
  connect thành công. Đây là rủi ro đã ghi nhận trong plan (catalog cấu hình rỗng → luôn `null`).
- Provider dùng `@ApplicationScope` giống `AdFlowGateway` (`@param:ApplicationScope scope`).
- Qualifier để `core.billing` không phụ thuộc trực tiếp `feature.premium` (config inject qua DI).

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
