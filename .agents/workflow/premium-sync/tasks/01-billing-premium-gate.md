---
id: "01"
title: "Premium gate: dẫn xuất trạng thái premium từ billing ownership"
status: in_review
depends_on: []
sdd_ref: docs/sdd/premium-sync.md#5-quy-tắc-nghiệp-vụ
---

# Task 01: Premium gate: dẫn xuất trạng thái premium từ billing ownership

## Mục tiêu

Tạo một `PremiumGate` thật dẫn xuất trạng thái premium từ `BillingRepository.products` (cờ
`owned` do Google Play cung cấp), theo đúng quy tắc nghiệp vụ: người dùng premium khi sở hữu ít
nhất một gói nằm trong danh sách premium do app cấu hình; gói tiêu dùng (coins) không tạo
premium; chưa có kết quả query thì coi như chưa premium.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/premium/PremiumProducts.kt` — thêm `PREMIUM_PRODUCT_IDS`.
- `app/src/main/java/com/wz/base/core/billing/BillingPremiumGate.kt` — file mới.
- `app/src/main/java/com/wz/base/core/billing/di/PremiumProductIds.kt` — file mới, qualifier.
- `app/src/test/java/com/wz/base/core/billing/BillingPremiumGateTest.kt` — file mới.

Không sửa DI binding của `PremiumGate` (task 02) và không sửa màn hình premium (task 03).

## Tiêu chí hoàn thành

- [ ] `PremiumProducts.PREMIUM_PRODUCT_IDS` chứa `premium_monthly` và `premium_lifetime`,
      không chứa `coins_pack`.
- [ ] `BillingPremiumGate` implement `PremiumGate`:
  - `isPremiumBlocking()` trả `true` khi tồn tại gói `owned` có `productId` nằm trong
    `PREMIUM_PRODUCT_IDS`, ngược lại `false`.
  - `observePremium()` phát `Flow<Boolean>` phản ánh trạng thái hiện tại, bắt đầu từ `false`
    khi chưa có kết quả query (products rỗng), dùng `distinctUntilChanged`.
- [ ] Unit test `BillingPremiumGateTest` (dùng fake `BillingRepository` hoặc `FakeBillingLibrary` +
    `BillingRepositoryImpl`) cover:
  - products rỗng → không premium.
  - owned gói premium → premium.
  - owned gói tiêu dùng (coins) → không premium.
  - sở hữu cả gói tiêu dùng + chưa sở hữu gói premium → không premium.
  - purchase update mua gói premium → `observePremium` chuyển sang `true`.
  - restore mang về gói premium → premium.
- [ ] `./gradlew testDebugUnitTest` chạy xanh.

## Ghi chú kỹ thuật

- Nguồn sự thật là `BillingRepository.products` (`StateFlow<List<StoreProduct>>`), không lưu
  trạng thái premium cục bộ — đúng SDD "premium phải xuất phát từ dữ liệu Google Play".
- Constructor: `@Inject constructor(repository: BillingRepository, @PremiumProductIds premiumProductIds: Set<String>)`.
- Dẫn xuất: `products.map { list -> list.any { it.owned && it.product.productId in premiumProductIds } }.distinctUntilChanged()`.
- `isPremiumBlocking()` đọc `.value` hiện tại của cùng flow dẫn xuất (dùng `stateIn` hoặc đọc
  `repository.products.value` trực tiếp).
- `@PremiumProductIds` là annotation `javax.inject.Qualifier` dùng cho binding ở task 02; nếu
  test unit tạo gate trực tiếp thì truyền `Set<String>` thường.

## Developer Notes

### Đã thay đổi

- `PremiumProducts.kt`: thêm `PREMIUM_PRODUCT_IDS: Set<String> = setOf("premium_monthly", "premium_lifetime")`
  (không chứa `coins_pack`).
- `core/billing/di/PremiumProductIds.kt` (mới): annotation `@PremiumProductIds` là `javax.inject.Qualifier`
  (giữ `@Retention(BINARY)` như qualifier `@ApplicationScope` sẵn có).
- `core/billing/BillingPremiumGate.kt` (mới): `BillingPremiumGate : PremiumGate` inject
  `BillingRepository` + `@PremiumProductIds Set<String>`. Dẫn xuất từ `repository.products`:
  premium khi `products.any { it.owned && it.product.productId in premiumProductIds }`, bọc
  `distinctUntilChanged()`. `isPremiumBlocking()` đọc `repository.products.value` trực tiếp;
  `observePremium()` trả cùng flow dẫn xuất. products rỗng (chưa có query) → `false`.
- `core/billing/BillingPremiumGateTest.kt` (mới): 6 test cover đủ các tiêu chí — dùng
  `BillingRepositoryImpl` thật + một `MutableFakeBillingLibrary` local (cho phép đổi
  `purchaseRecords` để phân biệt connect vs restore).

### Cách kiểm chứng

- `./gradlew :app:testDebugUnitTest --tests "com.wz.base.core.billing.BillingPremiumGateTest"`
  → 6/6 pass.
- `./gradlew :app:compileDebugKotlin` → sạch, không warning (đã dùng `@param:PremiumProductIds`
  để tránh warning KT-73255; khớp convention `@param:ApplicationScope` trong `AdFlowGateway`).
- `./gradlew :app:ktlintMainSourceSetCheck` → các file của task không còn vi phạm.

### Lưu ý ngoài phạm vi (không sửa vì nằm ngoài phạm vi task)

- Toàn bộ `./gradlew testDebugUnitTest` **không xanh do 2 test đã hỏng từ trước**:
  `BillingRepositoryImplTest` → `canceled purchase emits cancel event` và
  `purchase update flips owned flag and emits success event` đều fail vì
  `UncompletedCoroutinesError` (gọi `purchaseEvents.first()` sau khi `tryEmit` với
  `MutableSharedFlow` replay=0 nên emitter bị bỏ, `first()` treo). Đã xác nhận bằng
  `git stash` rằng chúng fail cả trên working tree sạch, không liên quan tới task này.
- `ktlintTestSourceSetCheck`/`ktlintCheck` toàn cục vẫn fail do vi phạm có sẵn trong
  `BillingRepositoryImplTest.kt`, `BillingRepository.kt`, `HomeActivity.kt`,
  `PremiumActivity.kt` (đều không thuộc phạm vi task).

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
