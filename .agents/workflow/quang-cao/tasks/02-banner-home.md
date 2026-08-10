---
id: "02"
title: "Banner quảng cáo cố định trên Home"
status: done
depends_on: []
sdd_ref: docs/sdd/quang-cao.md#4-cách-hoạt-động
---

# Task 02: Banner quảng cáo cố định trên Home

## Mục tiêu

Màn hình chính (Home) hiển thị một banner quảng cáo cố định, không che hay chặn thao tác của
người dùng với phần còn lại của màn hình; tự ẩn khi không có ad để hiển thị hoặc khi bị chặn bởi
premium/công tắc quảng cáo từ xa.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/app/WzBaseApplication.kt`:
  - Inject `AdServeGate` (`@Inject lateinit var adServeGate: AdServeGate` — binding thật, không
    optional ở tầng `AppModule`).
  - Thêm `loadWhen { adServeGate.isAdsEnabled() }` và `showWhen { adServeGate.isAdsEnabled() }`
    vào block `banner(AdPlacements.BANNER) { ... }` trong `initializeAdFlow()`.
- `app/src/main/res/layout/activity_home.xml` — thêm `com.adflow.core.banner.AdFlowBannerView`
  với `app:adflowPlacementId="banner"` (giá trị placement id: đây là hằng chuỗi trong
  `AdPlacements.BANNER`, không phải hardcode lại nếu XML có cách tránh trùng — chấp nhận hardcode
  chuỗi `"banner"` trong XML vì attribute không đọc được hằng Kotlin, miễn giá trị khớp
  `AdPlacements.BANNER`).
- Không sửa `HomeActivity.kt`/`HomeViewModel` trừ khi cần truy cập view (không bắt buộc nếu chỉ
  khai báo XML).

Không đổi các placement khác trong `initializeAdFlow()`.

## Tiêu chí hoàn thành

- [ ] Khi quảng cáo được phép hiện (không premium, công tắc quảng cáo bật) và banner tải thành
      công: Home hiển thị banner, không đè lên nội dung/nút khác của màn hình.
- [ ] Khi banner chưa tải xong, tải lỗi, hoặc bị chặn (do `loadWhen`/`showWhen` trả `false`):
      banner không chiếm chỗ trên layout (tự collapse — hành vi mặc định của
      `AdFlowBannerView.autoCollapse`).
- [ ] Khi người dùng đang premium HOẶC công tắc quảng cáo từ xa đang tắt: banner không được tải
      (`loadWhen` trả `false`) — không có network request nào tới mạng quảng cáo cho placement
      này.
- [ ] `./gradlew testDebugUnitTest` không phát sinh fail mới so với trước task.

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew ktlintCheck detekt lintDebug`
- Kiểm tra thủ công (chạy app debug, ad unit test AdMob): mở Home thấy banner hiện; giả lập
  premium/tắt remote config `ads_enabled` → banner biến mất khỏi layout.

## Ghi chú kỹ thuật

- **Bắt buộc:** dùng đúng field `AdServeGate` đã có sẵn từ `AppModule.provideAdServeGate` (không
  tạo composition gate riêng cho banner) — đây là nguồn sự thật duy nhất cho "quảng cáo có được
  phép hay không" trong toàn app, native ad (task 04) sẽ tái dùng đúng field này.
- `AdFlowBannerView` tự gọi `load()`/theo dõi state khi được attach vào window — không cần gọi gì
  thêm từ code Kotlin ngoài khai `placementId` (qua XML attr `app:adflowPlacementId` hoặc gán
  property `placementId` bằng code nếu cần logic điều kiện).
- `loadWhen`/`showWhen` nhận `AdRule` (`fun interface { isAllowed(placementId: String): Boolean }`)
  — vì `AdServeGate.isAdsEnabled()` không nhận tham số, có thể viết
  `AdRule { adServeGate.isAdsEnabled() }` (bỏ qua tham số `placementId`, hợp lệ vì SAM lambda).
  Cả `loadWhen` và `showWhen` nên set cùng rule để nhất quán với cách `shouldServe()` chặn cả load
  lẫn show ở Interstitial/App Open.
- `size = BannerSize.ADAPTIVE` đã có sẵn trong cấu hình hiện tại, giữ nguyên.

## Developer Notes

### Đã thay đổi

- Inject `AdServeGate` vào `WzBaseApplication` và áp dụng cùng rule
  `adServeGate.isAdsEnabled()` cho cả `loadWhen` và `showWhen` của placement `BANNER`.
- Thêm `AdFlowBannerView` cố định ở cuối layout Home, dùng placement `banner`, kích thước
  `wrap_content` và `autoCollapse` mặc định để không chiếm chỗ khi bị chặn/chưa có ad.
- Thêm test resource-level xác nhận Home có resource ID dành cho banner; test đã RED trước khi
  layout được cập nhật và GREEN sau implementation.
- Lượt xử lý feedback: thay test ID yếu bằng XML DOM parsing để xác nhận tag
  `com.adflow.core.banner.AdFlowBannerView` và `app:adflowPlacementId="banner"`; thêm test cho
  rule allow/block và dùng cùng `bannerAdRule` cho cả `loadWhen` và `showWhen`.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests com.wz.base.feature.home.HomeBannerLayoutTest` — pass.
- Lượt xử lý feedback: test mới pass với cả kiểm tra layout/placement và gate `true`/`false`.
- `./gradlew testDebugUnitTest` — 129 tests, 5 failure không liên quan trong
  `BillingRepositoryImplTest` và `PremiumViewModelTest`; các failure này không chạm vào file của
  task 02.
- `./gradlew ktlintCheck detekt lintDebug` — không hoàn tất do ktlint test-source báo lỗi có sẵn
  trong `AppModuleTest.kt` và `BillingRepositoryImplTest.kt`; detekt chạy qua. Chạy riêng
  `./gradlew lintDebug` cũng gặp các lỗi MissingTranslation có sẵn trong resources, bắt đầu tại
  `strings.xml:20` (`home_premium`). Lượt chạy sau còn báo ktlint main ở các file baseline
  `AppOpenForegroundController.kt`, `CachedPremiumGate.kt`, `BillingRepository.kt`,
  `PremiumActivity.kt` và `HomeActivity.kt`; không có lỗi còn lại trong test mới.

### Deviation / vấn đề còn lại (nếu có)

- Không có deviation trong phạm vi task. Kiểm tra thủ công với AdMob test ID chưa thực hiện trong
  môi trường này. Robolectric không resolve được `AdFlowBannerView` khi inflate layout, nên test
  layout dùng XML DOM parsing thay vì giả lập Activity.

## Review Feedback

### Lượt review 1

- Test `HomeBannerLayoutTest` chỉ assert `R.id.homeBanner != 0`; assertion này vẫn pass nếu
  `AdFlowBannerView` bị xoá khỏi `activity_home.xml`, dùng sai `adflowPlacementId`, hoặc đặt banner
  ngoài layout Home. Hãy thay bằng một kiểm tra thực sự đọc/inflate resource Home (có thể dùng
  Robolectric với cấu hình manifest/resources phù hợp hoặc một test instrumentation) để xác nhận
  có `AdFlowBannerView` và placement id đúng bằng `AdPlacements.BANNER`/`"banner"`.
- Bổ sung kiểm chứng rule gate nếu khả thi: khi `AdServeGate.isAdsEnabled()` trả `false`, cấu hình
  banner phải từ chối load/show; ít nhất test nên chứng minh rule được gắn cho placement thay vì
  chỉ kiểm tra wiring compile được.
- Không commit task cho tới khi test được nâng cấp và chạy lại verification.
