---
id: "03"
title: "Màn hình các gói hiển thị trạng thái premium"
status: done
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

### Đã thay đổi

- `app/src/main/java/com/wz/base/feature/premium/PremiumViewModel.kt`: inject `PremiumGate` (binding
  thật từ task 02) và expose `isPremium: StateFlow<Boolean>` =
  `premiumGate.observePremium().stateIn(viewModelScope, SharingStarted.Eagerly, premiumGate.isPremiumBlocking())`
  — khởi tạo từ `isPremiumBlocking()` hiện tại, luôn đọc từ gate (Google Play là nguồn sự thật).
- `app/src/main/java/com/wz/base/feature/premium/PremiumActivity.kt`: trong `initObserver`, collect
  `viewModel.isPremium` và set `binding.tvSubtitle.setText` giữa `premium_subtitle_premium` /
  `premium_subtitle_free`.
- `app/src/test/java/com/wz/base/feature/premium/PremiumViewModelTest.kt`: thêm param `premiumGate`
  (mock, `observePremium()` mặc định trả `emptyFlow()`) vào `createViewModel`; thêm 2 test:
  `isPremium seeds from isPremiumBlocking` và `isPremium updates when gate emits true then false`.

Không sửa `strings.xml` (đã có sẵn cả `premium_subtitle_free` lẫn `premium_subtitle_premium`) và không
sửa `PremiumAdapter` — nút Buy của gói đã owned đã disabled sẵn qua `StoreProduct.owned`
(`PremiumAdapter.kt:40-41`), đúng ghi chú "có thể ẩn/vô hiệu" của task.

### Cách kiểm chứng

- `./gradlew :app:testDebugUnitTest --tests "com.wz.base.feature.premium.PremiumViewModelTest.isPremium*"`
  → 2/2 pass.
- Full `PremiumViewModelTest`: 8 tests, chỉ 3 fail là failure có sẵn (restore/purchase message) —
  đã xác nhận chúng fail từ trước task 03 (không phải do thay đổi của task).
- Full `testDebugUnitTest`: 111 tests, chỉ 2 suite đỏ toàn các failure có sẵn
  (`BillingRepositoryImplTest` 2 + `PremiumViewModelTest` 3), không có failure mới.
- `ktlintMainSourceSetCheck`: `PremiumViewModel.kt` sạch (không vi phạm mới); `PremiumActivity.kt`
  vẫn còn 2 vi phạm có sẵn (unused `android.content.Intent`, import-ordering).

### Lưu ý ngoài phạm vi (không sửa vì nằm ngoài phạm vi task)

- 3 test `PremiumViewModelTest` (restore/purchase message) fail có sẵn — không thuộc phạm vi task 03.
- Vi phạm ktlint có sẵn trong `PremiumActivity.kt` (unused import `android.content.Intent` dòng 3,
  import-ordering), `BillingRepository.kt`, `HomeActivity.kt` — không sửa vì ngoài phạm vi task.

## Review Feedback

<!-- Để trống cho tới khi reviewer yêu cầu sửa. Nếu status chuyển thành
changes_requested, reviewer append vào đây: chính xác điều gì sai và cần sửa gì, để lượt
developer tiếp theo (có thể ở một phiên hoàn toàn khác) có đủ ngữ cảnh để hành động. -->
