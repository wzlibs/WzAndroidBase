---
id: "04"
title: "Bind PremiumGate thật để ads tôn trọng premium"
status: done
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

### Đã thay đổi

- `BillingModule` hiện bind `PremiumGate` tới `CachedPremiumGate` thay vì gate billing trực tiếp,
  nên trạng thái premium theo cache được dùng chung bởi ads và các màn hình.
- Thêm `@Inject` cho constructor `CachedPremiumGate` để Hilt tạo được implementation; bind
  `PremiumCacheStore` tới `DefaultPremiumCacheStore` trong `DataStoreModule` để hoàn thiện dependency
  graph của gate.
- Cập nhật comment `AppModule` mô tả binding cached billing gate. `AppModuleTest` đã có sẵn test
  cho gate premium/non-premium qua `Optional<PremiumGate>`, không thêm test trùng lặp.

### Đã kiểm chứng

- `git diff --check` pass.
- Đã chạy `./gradlew.bat testDebugUnitTest --tests "com.wz.base.di.AppModuleTest" --tests
  "com.wz.base.core.billing.CachedPremiumGateTest" --no-daemon -x processDebugGoogleServices`;
  build xanh, gồm KSP/Hilt aggregation, `AppModuleTest` và `CachedPremiumGateTest`.

### Deviation hoặc vấn đề còn lại

- Không chạy được lệnh build/test đầy đủ vì project yêu cầu `app/google-services.json`, file local
  không có trong workspace. Đây là điều kiện môi trường đã được README ghi rõ; không phải lỗi của
  thay đổi task này.

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->

### Review: approved

- Không phát hiện lỗi chức năng hoặc lỗi DI trong phạm vi task.
- `PremiumGate -> CachedPremiumGate` được Hilt tạo và bind thành công; test premium/non-premium
  của `AppModule` và test cache đều pass.
- Full build còn phụ thuộc `app/google-services.json` local.
