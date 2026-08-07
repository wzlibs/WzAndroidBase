---
id: "04"
title: "Bind PremiumGate thật để ads tôn trọng premium"
status: pending
depends_on:
  - "03"
sdd_ref: docs/sdd/premium-sync.md#2-phạm-vi
---

# Task 04: Bind PremiumGate thật để ads tôn trọng premium

## Mục tiêu

Nối `CachedPremiumGate` (task 03) vào DI để nó trở thành binding thật của `PremiumGate`. Khi đó
`AppModule.provideAdServeGate` (vốn đã đọc `Optional<PremiumGate>`) sẽ chặn quảng cáo khi người
dùng premium — bao gồm cả trường hợp premium theo cache khi chưa đồng bộ được với Google Play.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/billing/di/BillingModule.kt` — `@Binds` `PremiumGate` →
  `CachedPremiumGate`.
- `app/src/main/java/com/wz/base/di/AppModule.kt` — cập nhật doc/comment nếu cần (binding thật
  thay vì mặc định "never premium").
- `app/src/test/java/com/wz/base/di/AppModuleTest.kt` — thêm test cho trường hợp `Optional` có
  binding thật (dùng fake gate như test hiện có hoặc fake `CachedPremiumGate`).

Không sửa logic `AdFlowGateway`/`AdServeGate` — ads đã tự tôn trọng gate qua `shouldServe()`.

## Tiêu chí hoàn thành

- [ ] `@Binds` `PremiumGate` → `CachedPremiumGate` trong `BillingModule` (hoặc module DI phù hợp).
- [ ] App compile được; `./gradlew testDebugUnitTest` xanh (giữ nguyên các test AppModule hiện có).
- [ ] Có test chứng minh `AppModule.provideAdServeGate` với `Optional<PremiumGate>` chứa gate trả
      `isPremiumBlocking() == true` thì `isAdsEnabled() == false`, và ngược lại khi `false`
      thì `isAdsEnabled() == true` (nếu remote cho phép).

## Ghi chú kỹ thuật

- `AppModule.provideAdServeGate` hiện nhận `Optional<PremiumGate>`; khi có binding thật thì
  `Optional` không rỗng và ads bị chặn khi premium. Không cần đổi code logic của nó.
- `CachedPremiumGate` là `@Singleton`; đảm bảo nó được tạo trước khi ads load (ads load sau
  consent trong splash — đã đủ muộn để cache được đọc).
- Không đổi `@BindsOptionalOf PremiumGate` trong `AppModule` (giữ để app không có billing vẫn
  hoạt động; binding thật sẽ override optional).

## Developer Notes

<!-- Để trống bởi architect. Được developer điền khi nộp để review: tóm tắt những gì đã
thay đổi và cách kiểm chứng, để reviewer (hoặc một developer khác ở phiên sau) có đầy đủ
ngữ cảnh mà không cần lịch sử hội thoại. -->

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
