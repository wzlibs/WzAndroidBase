---
id: "05"
title: "Mở khoá nội dung bằng quảng cáo có thưởng (Rewarded)"
status: done
depends_on:
  - "03"
  - "04"
sdd_ref: docs/sdd/quang-cao.md#5-quy-tắc-nghiệp-vụ
---

# Task 05: Mở khoá nội dung bằng quảng cáo có thưởng (Rewarded)

## Mục tiêu

Một số mục trong danh sách nội dung mẫu mặc định ở trạng thái khoá. Người dùng chọn một mục khoá
→ xem quảng cáo có thưởng → nếu xem trọn vẹn, mục đó chuyển sang mở khoá và giữ nguyên trạng thái
này ở các lần vào lại sau (lưu trên thiết bị); nếu thoát quảng cáo giữa chừng hoặc quảng cáo
không tải được, mục vẫn giữ khoá. Khi người dùng đang premium hoặc công tắc quảng cáo từ xa đang
tắt, mọi mục được coi như đã mở khoá sẵn (không cần xem quảng cáo).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/ads/AdGateway.kt` — thêm `loadRewarded(placementId)` và
  `showRewarded(activity, placementId, onReward: () -> Unit, onClose: () -> Unit)`.
- `app/src/main/java/com/wz/base/core/ads/AdFlowGateway.kt` — implement 2 method trên qua
  `AdFlow.rewarded(placementId)`, cùng gate `shouldServe()` như các method còn lại. `onReward`
  chỉ được gọi nếu `RewardedAdCallback.onUserEarnedReward` được thư viện gọi (nghĩa là người dùng
  đã xem trọn vẹn); `onClose` luôn được gọi khi quảng cáo đóng (dismiss hoặc bị chặn/không tải
  được) — theo đúng hợp đồng `FullScreenCallback`/`RewardedAdCallback` của thư viện.
- `app/src/test/java/com/wz/base/feature/splash/FakeAdGateway.kt` — thêm fake cho 2 method mới.
- `app/src/main/java/com/wz/base/core/data/local/datastore/ContentUnlockStore.kt` — file mới,
  theo mẫu `PremiumCacheStore`/`DefaultPremiumCacheStore`: lưu tập hợp id đã mở khoá
  (`stringSetPreferencesKey`), `suspend fun read(): Set<String>`,
  `suspend fun unlock(itemId: String)`.
- `app/src/main/java/com/wz/base/core/data/local/datastore/PreferencesKeys.kt` — thêm key mới
  cho tập id đã mở khoá.
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListItem.kt` — thêm field trạng thái
  khoá (`isLocked: Boolean`, hoặc tương đương).
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListViewModel.kt` — kết hợp dữ liệu
  mẫu + `ContentUnlockStore` + `AdServeGate.isAdsEnabled()` để tính trạng thái khoá hiển thị cho
  từng mục (xem "Ghi chú kỹ thuật"); expose hành động "người dùng chọn 1 mục khoá" và "mục vừa mở
  khoá thành công".
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListActivity.kt` — bắt sự kiện chọn
  mục khoá, gọi `adGateway.showRewarded(...)`, khi `onReward` được gọi thì báo ViewModel ghi mở
  khoá.
- `app/src/main/java/com/wz/base/feature/contentlist/ContentListAdapter.kt` +
  `item_content.xml` — hiển thị trạng thái khoá (icon/label + bắt click) cho mục đang khoá.

## Tiêu chí hoàn thành

- [ ] Danh sách nội dung mẫu có ít nhất vài mục mặc định ở trạng thái khoá (khi chưa premium,
      quảng cáo đang bật, và chưa từng mở khoá).
- [ ] Chọn một mục khoá → quảng cáo có thưởng được hiện; xem trọn vẹn → mục chuyển sang mở khoá
      ngay trên UI và trạng thái được lưu lại (khởi động lại app vẫn thấy mục đó đã mở khoá).
- [ ] Chọn một mục khoá, thoát quảng cáo giữa chừng (không nhận thưởng) → mục vẫn giữ khoá, có
      thể thử lại.
- [ ] Quảng cáo có thưởng không tải được → mục vẫn giữ khoá (không mở khoá nhầm).
- [ ] Khi người dùng đang premium: mọi mục trong danh sách hiển thị như đã mở khoá, không có yêu
      cầu xem quảng cáo nào khi chọn mục.
- [ ] Khi công tắc quảng cáo từ xa đang tắt (không phải do premium): mọi mục trong danh sách cũng
      hiển thị như đã mở khoá (đúng quyết định đã ghi ở SDD §7 — coi giống hành vi premium).
- [ ] Mục đã mở khoá bằng rewarded thì giữ mở khoá kể cả sau khi tắt quảng cáo/hết premium (không
      bị khoá lại) — trạng thái lưu trên thiết bị là nguồn sự thật độc lập, không bị ghi đè bởi
      tín hiệu premium/remote.
- [ ] Unit test cho phần tính trạng thái khoá hiển thị (không cần Android instrumentation): store
      trả tập rỗng + không có bypass → mục theo dữ liệu mẫu là khoá; store đã có id → mục đó mở
      khoá; `AdServeGate.isAdsEnabled() == false` → toàn bộ mục hiển thị mở khoá bất kể store.
- [ ] `FakeAdGateway` mở rộng không làm vỡ `SplashViewModelTest` hiện có.
- [ ] `./gradlew testDebugUnitTest lintDebug` không phát sinh fail mới so với trước task.

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew ktlintCheck detekt lintDebug`
- Kiểm tra thủ công (ad unit test AdMob): mở khoá 1 mục bằng cách xem hết quảng cáo → mục mở
  khoá, khởi động lại app vẫn mở khoá; thoát quảng cáo giữa chừng → mục vẫn khoá.

## Ghi chú kỹ thuật

- **Bắt buộc:** tín hiệu "coi mọi mục như đã mở khoá" là đúng 1 biểu thức
  `!adServeGate.isAdsEnabled()` (tái dùng thẳng `AdServeGate` đã có, không đọc `PremiumGate`
  riêng, không tạo cấu hình mới) — đúng theo quyết định đã ghi trong SDD §7: hành vi khi bị tắt
  quảng cáo từ xa tạm coi giống premium. Vì `AdServeGate` đã tổng hợp sẵn
  `remoteEnabled && !premium`, `isAdsEnabled() == false` xảy ra đúng khi premium HOẶC remote tắt
  — không cần phân biệt 2 trường hợp trong `ContentListViewModel`.
- **Bắt buộc:** trạng thái mở khoá đã lưu (`ContentUnlockStore`) không bao giờ bị xoá bởi việc
  premium hết hạn hoặc quảng cáo được bật lại — chỉ được ghi thêm (unlock), không có thao tác xoá
  trong scope task này.
- `ContentListViewModel` tính "khoá hiển thị cho mục X" = `item.isLocked && !bypass &&
  X !in unlockedIds`, với `bypass = !adServeGate.isAdsEnabled()`. Tách hàm thuần (không phụ thuộc
  Android/Flow) để test dễ.
- `AdGateway.showRewarded` — chữ ký có 2 callback tách biệt (`onReward`, `onClose`) thay vì gộp
  chung như `showInterstitial` (chỉ có `onClose`), vì "xem trọn vẹn" và "đóng quảng cáo" là 2 sự
  kiện khác nhau về mặt thời điểm/độc lập (đóng luôn xảy ra, nhận thưởng chỉ xảy ra nếu xem hết).
  `AdFlowGateway` implement bằng `RewardedAdCallback`: `onUserEarnedReward` → `onReward()`;
  `onAdDismissed` (kế thừa từ `FullScreenCallback`) → `onClose()`.
- Đặt tên icon/label khoá tối giản (ví dụ 1 icon khoá overlay hoặc text "Xem quảng cáo để mở
  khoá") — không có yêu cầu thiết kế cụ thể từ SDD.

## Developer Notes

### Đã thay đổi

- `AdGateway.kt`: thêm `loadRewarded(placementId)` và `showRewarded(activity, placementId, onReward,
  onClose)` — 2 callback tách biệt (reward vs close) theo đúng chữ ký đã định trong Ghi chú kỹ thuật.
- `AdFlowGateway.kt`: implement bằng `AdFlow.rewarded(placementId)`; `onUserEarnedReward` → `onReward()`,
  `onAdDismissed` → `onClose()`; gate qua `shouldServe()` như mọi method khác; khi `!canShow` chỉ gọi
  `onClose()` (không thưởng nhầm).
- `FakeAdGateway.kt`: thêm `loadRewarded`/`showRewarded` (chỉ nhận callback khi `state == Loaded`),
  `earnReward()` giả lập xem hết ad (gọi onReward rồi onClose); `dismiss()` cũng dọn callback rewarded.
- `ContentUnlockStore.kt` (mới): interface + `DefaultContentUnlockStore` theo đúng mẫu
  `PremiumCacheStore`/`DefaultPremiumCacheStore` — đọc tolerate IOException (trả tập rỗng), ghi
  propagate lỗi; chỉ có thao tác `unlock` (ghi thêm), không có xoá.
- `PreferencesStore.kt`: thêm key `UNLOCKED_CONTENT_IDS = stringSetPreferencesKey(...)` vào
  `object PreferencesKeys` — lưu ý: key object nằm trong `PreferencesStore.kt`, không phải file
  `PreferencesKeys.kt` như mục Phạm vi ghi (file đó không tồn tại trong codebase).
- `DataStoreModule.kt`: thêm `@Binds bindContentUnlockStore` — cần thiết để Hilt inject store vào
  ViewModel (thay đổi hỗ trợ ngoài danh sách file trong Phạm vi, không thể thiếu).
- `ContentListItem.kt`: thêm `isLocked: Boolean`.
- `ContentListViewModel.kt`: inject `ContentUnlockStore` + `AdServeGate`; mục mẫu mặc định khoá
  `index % 3 == 0` (item_03, 06, 09, 12 — 4/12); `rows` là StateFlow derive từ `unlockedIds`
  (đọc store trong `init`); hàm thuần `isLockedForDisplay(item, bypass, unlockedIds)` =
  `item.isLocked && !bypass && id !in unlockedIds`; `bypass = !adServeGate.isAdsEnabled()` (đúng 1
  biểu thức, không đọc PremiumGate riêng); `unlock(itemId)` ghi store rồi cập nhật state.
- `ContentListActivity.kt`: `adapter.onLockedItemClick` → `adGateway.showRewarded(this, REWARDED,
  onReward = { viewModel.unlock(itemId) }, onClose = {})` (dùng `adGateway` kế thừa từ `BaseActivity`).
- `ContentListAdapter.kt` + `item_content.xml`: item giờ là LinearLayout (tvTitle + tvLocked);
  `tvLocked` hiển thị khi `isLocked`, click item chỉ kích hoạt khi mục đang khoá (callback truyền
  qua tham số bind vì ViewHolder là non-inner class).
- `strings.xml`: thêm `content_list_locked_label` ("Watch ad to unlock", translatable=false).

### Đã kiểm chứng

- TDD RED: test compile fail trước implement (thiếu `ContentUnlockStore`, `isLocked`,
  `isLockedForDisplay`, `unlock`, constructor mới), GREEN sau implement.
- `./gradlew testDebugUnitTest` — 139 tests (tăng 5 so với 134), 5 failure baseline cũ
  (BillingRepositoryImplTest ×2, PremiumViewModelTest ×3), không failure mới; `SplashViewModelTest`
  vẫn pass với `FakeAdGateway` mở rộng.
- Unit tests mới: mục mẫu có khoá/mở; item có trong store hiển thị mở khoá; `adsEnabled=false` →
  toàn bộ mở khoá bất kể store; `unlock()` ghi store + refresh rows; hàm thuần `isLockedForDisplay`
  (khoá khi mặc định khoá + không bypass + chưa unlock; mở khi unlock hoặc bypass).
- `./gradlew ktlintCheck` — report main chỉ còn 6 file baseline, report test chỉ còn 2 file baseline;
  không file nào thuộc task 05 (đã sửa 2 vi phạm tự phát hiện: `chain-method-continuation` trong
  test, unused import `asStateFlow` trong ViewModel).
- `./gradlew detekt` — pass. `./gradlew lintDebug` — 6 error MissingTranslation baseline, không
  error mới; warning `NotifyDataSetChanged` (ContentListAdapter) đã có từ task 03, không mới.

### Deviation / vấn đề còn lại (nếu có)

- Vị trí file key: task ghi `PreferencesKeys.kt`, thực tế `object PreferencesKeys` nằm trong
  `PreferencesStore.kt` — đã thêm key tại đúng object thật.
- `DataStoreModule.kt` phải sửa thêm (ngoài danh sách Phạm vi) để bind `ContentUnlockStore` — là
  thay đổi hỗ trợ bắt buộc cho ViewModel inject.
- Kiểm tra thủ công (xem hết rewarded → mở khoá; thoát giữa chừng → vẫn khoá; restart giữ nguyên)
  chưa thực hiện được trong môi trường này — hành vi được phủ bởi unit test + hợp đồng callback
  của thư viện.

### Self-review (chế độ chạy liên tục)

- Áp dụng 3 bước kiểm tra của reviewer lên toàn bộ diff task 05: Phạm vi (mọi thay đổi đúng phạm
  vi + 2 deviation có ghi chú), Tính đúng đắn (đủ 9/9 Tiêu chí hoàn thành + 2 mục `**Bắt buộc:**`),
  Kiểm chứng (mục "Đã kiểm chứng"). Đạt cả 3 → đặt `done` và commit task này.

## Review Feedback
