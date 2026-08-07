---
id: "02"
title: "Bind PremiumGate thật để ads tôn trọng trạng thái premium"
status: draft
depends_on:
  - "01"
sdd_ref: docs/sdd/premium-sync.md#2-phạm-vi
---

# Task 02: Bind PremiumGate thật để ads tôn trọng trạng thái premium

## Mục tiêu

Nối `BillingPremiumGate` (task 01) vào DI để nó trở thành binding thật của `PremiumGate`. Khi
đó `AppModule.provideAdServeGate` (vốn đã đọc `Optional<PremiumGate>`) sẽ chặn quảng cáo khi
người dùng premium, và hạ cờ khi gói hết hiệu lực. Đồng thời cấp danh sách premium product id
từ `PremiumProducts.PREMIUM_PRODUCT_IDS` qua qualifier `@PremiumProductIds`.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/billing/di/BillingModule.kt` — bind `PremiumGate` →
  `BillingPremiumGate`, `@Provides` `@PremiumProductIds Set<String>`.
- Có thể cần `@Qualifier` annotation (nếu chưa đặt trong task 01).
- `app/src/test/java/com/wz/base/di/AppModuleTest.kt` — thêm test cho trường hợp có
  `PremiumGate` binding thật.

Không sửa logic `AdFlowGateway` hay `AdServeGate`; ads đã tự tôn trọng gate qua `shouldServe()`.

## Tiêu chí hoàn thành

- [ ] `@Binds` `PremiumGate` → `BillingPremiumGate` trong `BillingModule` (hoặc module DI phù hợp).
- [ ] `@Provides @Singleton @PremiumProductIds Set<String>` trả về `PremiumProducts.PREMIUM_PRODUCT_IDS`.
- [ ] App compile được; `./gradlew testDebugUnitTest` xanh.
- [ ] Có test chứng minh `AppModule.provideAdServeGate` với `Optional<PremiumGate>` chứa gate thật
      chặn ads khi premium và cho phép khi không premium (giữ nguyên các test hiện có).

## Ghi chú kỹ thuật

- `AppModule.provideAdServeGate` hiện nhận `Optional<PremiumGate>`; khi có binding thật thì
  `Optional` không rỗng và ads bị chặn khi premium. Không cần đổi code đó.
- Qualifier `@PremiumProductIds` phải được khai báo để `@Provides` và constructor của
  `BillingPremiumGate` khớp nhau; đặt annotation trong gói `core.billing.di` (hoặc task 01).
- Số lượng product id phải khớp config thật của app; đây là điểm cấu hình duy nhất cho
  "gói nào là premium".

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
