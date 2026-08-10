---
id: "06"
title: "Dọn HomeActivity listener trùng + bổ sung adapter/gate tests"
status: in_review
depends_on: ["02", "04"]
sdd_ref: docs/sdd/quang-cao.md#màn-hình-danh-sách-nội-dung
---

# Task 06: Dọn HomeActivity listener trùng + bổ sung adapter/gate tests

## Mục tiêu

Bỏ code chết trên `HomeActivity` (nút premium được set listener 2 lần, lần đầu navigate
nhầm sang màn content list) và bổ sung unit test phủ logic mới: view-type/DiffUtil của
adapter và khả năng rebuild rows theo gate của ViewModel (JVM thuần, đúng pattern test hiện
có của project).

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/feature/home/HomeActivity.kt` — chỉ dọn listener trùng,
  giữ hành vi navigate premium có ads.
- `app/src/test/java/com/wz/base/feature/contentlist/` — test adapter (mới) + bổ sung
  test gate reactive cho ViewModel.
- Không sửa `ContentListViewModelTest` cũ trừ khi cần thích ứng API (cố gắng giữ).

## Tiêu chí hoàn thành

- [ ] `HomeActivity` chỉ còn 1 listener cho `btnNavigateToPremiumScreen` (đi tới
      `PremiumActivity` qua `navigateWithAd` như hiện hữu); nút content list giữ nguyên.
- [ ] Test adapter: assert view type mapping (item vs native ad) và DiffUtil
      `areItemsTheSame`/`areContentsTheSame` cho các cặp row đại diện.
- [ ] Test ViewModel: khi gate flow đổi enabled→disabled, rows rebuild (item khoá → mở
      khoá) mà không cần unlock store; và ngược lại.
- [ ] Toàn bộ test contentlist xanh (bỏ qua 5 failure billing/premium pre-existing đã ghi
      nhận).

## Verification

- `./gradlew testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"`
- `./gradlew testDebugUnitTest --tests "com.wz.base.feature.settings.*"` (sanh sách cho
      base adapter cũ)

## Ghi chú kỹ thuật

- Hướng test adapter JVM thuần (project không dùng Robolectric): tách `viewTypeOf(item)`
  và `diffCallback` thành member `internal`/companion có thể gọi trực tiếp từ test —
  pattern tương tự `ContentListViewModel.isLockedForDisplay` đang được test trực tiếp.
- Gate reactive test: fake gate implement `AdServeGate` với `MutableStateFlow<Boolean>` —
  không dùng SAM lambda vì cần đổi trạng thái giữa test.
- HomeActivity: xoá block `setOnClickListener` navigate sang ContentList đầu tiên — đây là
  copy-paste sai, listener sau đang ghi đè nó.

## Developer Notes

<!-- Developer điền trước khi chuyển task sang done -->

### Đã thay đổi

- `HomeActivity`: xoá block `setOnClickListener` đầu tiên của `btnNavigateToPremiumScreen` (đăng ký trùng, bị ghi đè bởi block `navigateWithAd` phía sau — block đầu là `navigate(PremiumActivity, ...)` không qua interstitial). Giữ 1 listener duy nhất đi tới PremiumActivity qua `navigateWithAd`. Lưu ý: nội dung block đầu thực tế navigate PremiumActivity (không phải ContentListActivity như ghi nhận ban đầu khi review — file không đổi so với HEAD, đã kiểm tra `git diff`).
- Sửa luôn 3 violation ktlint có sẵn trong `HomeActivity` (file nằm trong phạm vi task): `onCreateBinding` body 1 dòng, trailing comma cho `navigateWithAd`, blank line trước `}` — sau sửa file sạch ktlint.
- Test mới `ContentListAdapterTest` (JVM thuần, 7 test): `viewTypeOf` (item → CONTENT_ITEM, native → NATIVE_AD_ITEM), `diffCallback.areItemsTheSame` (cùng id / khác id / khác row kind / native-native), `areContentsTheSame` (equal / khác lock / khác kind / native-native).

### Đã kiểm chứng

- `testDebugUnitTest --tests "com.wz.base.feature.contentlist.*"` → BUILD SUCCESSFUL (giờ 15 test trong package).
- `compileDebugKotlin` → BUILD SUCCESSFUL.
- `ktlintMainSourceSetCheck`: HomeActivity còn 0 violation; BUILD FAILED chỉ do 5 file baseline pre-existing (AppOpenForegroundController, BillingRepository, CachedPremiumGate, BillingModule, PremiumActivity) — không thuộc phạm vi.
- Full suite `testDebugUnitTest`: 149 tests, 5 fail = đúng 5 pre-existing (2 BillingRepositoryImplTest + 3 PremiumViewModelTest) đã ghi nhận từ trước rework — không phát sinh failure mới.

### Deviation / vấn đề còn lại (nếu có)

- Test reactive gate đã làm ở task 04 (ghi chú tại đó) — task này bổ sung adapter test + dọn Home như kế hoạch.
- Chưa verify lại trên máy sau khi dọn HomeActivity (thay đổi nhỏ, logic điều hướng giữ nguyên; bản trước đã verify toàn bộ luồng ở task 05).

