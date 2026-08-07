---
id: "02"
title: "Bind PremiumGate thật để ads tôn trọng trạng thái premium"
status: done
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

### Đã thay đổi

- `app/src/main/java/com/wz/base/core/billing/di/BillingModule.kt`:
  - Thêm `@Provides @Singleton @PremiumProductIds Set<String>` (`providePremiumProductIds`) trong
    `BillingLibraryModule`, trả về `PremiumProducts.PREMIUM_PRODUCT_IDS` — điểm cấu hình duy nhất
    cho "gói nào là premium".
  - Thêm `@Binds @Singleton abstract fun bindPremiumGate(impl: BillingPremiumGate): PremiumGate`
    trong `BillingModule` — binding thật cho `PremiumGate`, khiến `Optional<PremiumGate>` trong
    `AppModule.provideAdServeGate` nhận instance thật và ads bị chặn khi premium.
- `app/src/test/java/com/wz/base/di/AppModuleTest.kt`: thêm 2 test dùng gate **thật**
  `BillingPremiumGate` (qua `BillingRepositoryImpl` + `FakeBillingLibrary`): không sở hữu gói
  premium → ads được phép; sở hữu gói premium → ads bị chặn. Giữ nguyên 5 test hiện có (overload
  `gate(PremiumGate, Boolean)` riêng cho gate thật, không đổi helper cũ).

### Cách kiểm chứng

- `./gradlew :app:testDebugUnitTest --tests "com.wz.base.di.AppModuleTest" --tests "com.wz.base.core.billing.BillingPremiumGateTest"`
  → AppModuleTest 7/7 pass (5 cũ + 2 mới), BillingPremiumGateTest 6/6 pass.
- `./gradlew :app:ktlintMainSourceSetCheck` → không có vi phạm ở 2 file thuộc phạm vi task
  (BillingModule.kt, AppModuleTest.kt không xuất hiện trong report).

### Lưu ý ngoài phạm vi (không sửa vì nằm ngoài phạm vi task)

- Toàn bộ `./gradlew testDebugUnitTest` vẫn đỏ do các failure có sẵn (không do task này):
  - `BillingRepositoryImplTest` → 2 test fail (`canceled purchase emits cancel event`,
    `purchase update flips owned flag...`) vì `UncompletedCoroutinesError` — đã ghi nhận ở task 01.
  - `PremiumViewModelTest` → 3 test fail (message restore/purchase, `expected:[...] but was:[]`).
    Đã xác nhận bằng `git stash` (bỏ thay đổi task 02) rằng chúng fail cả trên working tree không
    có thay đổi của task này — failure có sẵn, không liên quan tới task 02.
  - `ktlintMainSourceSetCheck` fail do vi phạm có sẵn trong `BillingRepository.kt`, `HomeActivity.kt`,
    `PremiumActivity.kt` (đều không thuộc phạm vi task).

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
