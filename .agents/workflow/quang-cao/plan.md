# Plan: Luồng quảng cáo chi tiết cho base project

## Mục tiêu

Hoàn thiện luồng quảng cáo của base project sang đủ 5 loại quảng cáo đã đăng ký (interstitial
đã có; App Open, Banner, Native, Rewarded mới chỉ đăng ký test ID nhưng chưa có màn hình nào
dùng), gắn vào các thời điểm/nghiệp vụ thực tế trong app, cùng tuân theo bộ quy tắc chung sẵn có
(đồng ý người dùng, khoảng cách tối thiểu, tự tắt khi premium hoặc bị tắt từ xa) — để một app mới
tạo từ base project chỉ cần đổi ID quảng cáo là chạy được toàn bộ luồng.

## Tham chiếu SDD

- `docs/sdd/quang-cao.md`

## Phạm vi kỹ thuật

Codebase hiện tại đã có sẵn:

- `core/ads/AdGateway` (+ `AdFlowGateway` impl) — hiện chỉ có `loadInterstitial`/`showInterstitial`/
  `observeState`/`requestConsentIfNeeded`, tất cả đều gate qua `AdFlowGateway.shouldServe()` (dựa
  trên `Optional<AdServeGate>`).
- `core/ads/AdServeGate` — interface 1 hàm `isAdsEnabled()`; composition thật nằm ở
  `di/AppModule.provideAdServeGate` (`@Provides @Singleton`, không phải optional ở tầng này):
  `remoteEnabled (remote config "ads_enabled") && !premium (Optional<PremiumGate>)`.
- `core/ads/AdPlacements` — đã khai đủ 6 hằng số placement id: `SPLASH_INTERSTITIAL`,
  `NAVIGATION_INTERSTITIAL`, `APP_OPEN`, `REWARDED`, `BANNER`, `NATIVE`.
- `app/WzBaseApplication.initializeAdFlow()` — đã gọi `AdFlow.initialize` đăng ký cả 6 placement
  (interstitial x2, appOpen, rewarded, banner, native) với AdMob test ad unit ID riêng cho từng
  loại (`AdMobTestIds`); đây chính là "1 chỗ duy nhất" để sau này đổi sang ID thật — **không cần
  thêm chỗ cấu hình ID nào khác** ở các task dưới đây.
- `feature/splash/SplashViewModel` + `SplashActivity` — luồng consent + splash/nav interstitial
  hoàn chỉnh, có test (`SplashViewModelTest`, `FakeAdGateway`).
- `core/ui/BaseActivity` — `executeWithAd`/`navigateWithAd` dùng `AdGateway.showInterstitial` cho
  quảng cáo chuyển màn hình; mọi Activity kế thừa lớp này.
- Thư viện `adflow` (nguồn tại `~/projects/adflow-android`, dùng qua JitPack) cung cấp sẵn:
  - `AdFlowConfigScope`: mọi loại placement đều có `loadWhen(rule: AdRule)` / `showWhen(rule)`
    (`AdRule` là `fun interface { isAllowed(placementId): Boolean }`) — cơ chế gate khai báo được
    ở tầng DSL, độc lập với `AdGateway`.
  - `AppOpenAd`/`InterstitialAd`/`RewardedAd` đều implement chung `FullScreenAd` (`canShow`,
    `show(activity, callback)`, `load()`, `state`) — cùng hình dạng API với `interstitial` hiện
    có trong `AdFlowGateway`.
  - `AppOpenPlacementScope.autoShowOnForeground` — cờ để lib tự show App Open mỗi khi app quay
    lại foreground (dùng `ProcessLifecycleOwner` + `Application.ActivityLifecycleCallbacks` nội
    bộ). **Quyết định: không dùng cờ này** — nó tự kích hoạt ngay ở lần foreground đầu tiên (cold
    start), trong khi SDD §5 yêu cầu App Open không hiện ở cold start (đã có splash lo); tách
    biệt đúng "cold start vs quay lại từ nền" bằng cờ này sẽ phụ thuộc thứ tự đăng ký
    `Lifecycle.Observer` — không chắc chắn. Task 01 tự dựng phần điều phối này ở tầng app, tái
    dùng đúng pattern `AdGateway.shouldServe()` đã có và đã test được qua `FakeAdGateway`.
  - `AdFlowBannerView`/`AdFlowNativeAdView` — custom `View` tự quản lý toàn bộ vòng đời (tự
    `load()`, tự lease/bind ad khi sẵn sàng, tự collapse khi bị chặn) — chỉ cần khai
    `placementId` và đặt vào layout, không có entry point nào để tự tay gọi qua `AdGateway`. Vì
    vậy Banner/Native **bắt buộc** dùng cơ chế `loadWhen`/`showWhen` ở DSL đăng ký (khác App
    Open/Rewarded, vẫn đi qua `AdGateway`), tham chiếu `AdServeGate` inject thẳng vào
    `WzBaseApplication`.
  - `NativePlacementScope.renderer = null` → dùng renderer mặc định của adapter mạng
    (`adflow-admob` có sẵn `DefaultMediumNativeAdRenderer`) — không cần tự viết renderer.
- `core/data/local/datastore` — mẫu `PremiumCacheStore`/`DefaultPremiumCacheStore` (Preferences
  DataStore, đọc tolerate lỗi, ghi propagate lỗi) làm khuôn cho store mới lưu trạng thái mở khoá.
- `core/ui/BaseAdapter<T, VB>` — `ListAdapter` 1 loại ViewHolder duy nhất; **không** hỗ trợ nhiều
  view type nên không tái dùng được cho danh sách trộn nội dung + native ad (task 04 tự viết
  adapter riêng cho màn hình mới, không sửa `BaseAdapter`).
- `feature/home/HomeActivity` — màn hình chính hiện chỉ có 1 nút "Go Premium"; layout
  `activity_home.xml` là `LinearLayout` đơn giản.

Khoảng trống cần lấp (5 task, xem "Danh sách Task"):

1. App Open: mở rộng `AdGateway` (`loadAppOpen`/`showAppOpen`, cùng hình dạng với
   `loadInterstitial`/`showInterstitial`) + 1 bộ điều phối foreground ở tầng app (phân biệt cold
   start vs quay lại từ nền, lấy Activity hiện tại) gọi vào `AdGateway` đó.
2. Banner cố định trên `HomeActivity` — thêm `AdFlowBannerView` vào layout, thêm `loadWhen`/
   `showWhen` cho placement `BANNER` trong `initializeAdFlow()`.
3. Màn hình danh sách nội dung mẫu (khung + điều hướng từ Home) — chưa có ads/khoá, chỉ dựng UI +
   data mẫu.
4. Native ad xen giữa danh sách của màn hình task 03 — adapter nhiều view type + `loadWhen`/
   `showWhen` cho placement `NATIVE` (tái dùng field `AdServeGate` đã inject ở task 02).
5. Mở khoá mục nội dung bằng Rewarded — mở rộng `AdGateway` (`loadRewarded`/`showRewarded`), store
   lưu id đã mở khoá (DataStore, mẫu theo `PremiumCacheStore`), và quy tắc "premium hoặc quảng cáo
   bị tắt từ xa → mọi mục coi như đã mở khoá" — tái dùng thẳng
   `AdServeGate.isAdsEnabled() == false` làm tín hiệu duy nhất (đúng theo SDD §7: hành vi tắt từ
   xa tạm coi giống premium), không cần đọc `PremiumGate` riêng.

Không đổi cách gate của interstitial hiện có (`shouldServe()` trong `AdFlowGateway`) — vẫn hoạt
động và đã có test, chỉ mở rộng thêm method mới cho App Open/Rewarded theo đúng pattern đó.

## Rủi ro / câu hỏi còn mở

- Mở rộng `AdGateway` (task 01, 05) làm `FakeAdGateway` (dùng trong `SplashViewModelTest`) không
  còn implement đủ interface — cả 2 task đó phải cập nhật `FakeAdGateway` (thêm fake method mới)
  trong cùng lần sửa, nếu không `./gradlew testDebugUnitTest` sẽ không compile được.
- Thứ tự đăng ký `Lifecycle.Observer` giữa các placement khi `AdFlow.initialize()` chạy không có
  tài liệu chính thức đảm bảo — task 01 chủ động không phụ thuộc hành vi đó (xem "Phạm vi kỹ
  thuật"), nhưng nếu sau này có nhu cầu dùng `autoShowOnForeground`, cần đánh giá lại rủi ro này.
- Banner/Native dùng `loadWhen`/`showWhen` ở tầng DSL (task 02, 04) trong khi Interstitial/App
  Open/Rewarded dùng `shouldServe()` ở tầng `AdGateway` (task 01, 05) — 2 cơ chế song song cho
  cùng 1 quy tắc nghiệp vụ, vì Banner/Native là `View` tự quản lý, không có entry point nào khác
  để chặn. Cả 2 cơ chế cùng đọc từ 1 `AdServeGate` composition duy nhất
  (`AppModule.provideAdServeGate`) nên không lệch kết quả — chỉ khác chỗ được gọi.
- Nội dung/số lượng mục trong danh sách mẫu (task 03) không bị ràng buộc bởi SDD — chọn số lượng
  đủ minh hoạ (vd. 10-12 mục, khoảng 1/3 mặc định khoá) là quyết định implementation, không phải
  acceptance criterion.

## Danh sách Task

Chỉ liệt kê thông tin tĩnh: thứ tự và dependency, do architect quyết định một lần. Không
có cột status; muốn biết trạng thái hiện tại thì đọc đúng task file.

| id | title | depends_on |
|---|---|---|
| 01 | App Open: quảng cáo khi quay lại app từ nền | — |
| 02 | Banner quảng cáo cố định trên Home | — |
| 03 | Màn hình danh sách nội dung mẫu (khung + điều hướng) | — |
| 04 | Native ad xen giữa danh sách nội dung | 02, 03 |
| 05 | Mở khoá nội dung bằng quảng cáo có thưởng (Rewarded) | 03, 04 |
