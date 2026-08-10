---
id: "01"
title: "App Open: quảng cáo khi quay lại app từ nền"
status: done
depends_on: []
sdd_ref: docs/sdd/quang-cao.md#4-cách-hoạt-động
---

# Task 01: App Open: quảng cáo khi quay lại app từ nền

## Mục tiêu

App hiện quảng cáo toàn màn hình App Open khi người dùng quay lại app sau khi đã rời sang nền
(mở app khác, khoá máy...), nhưng KHÔNG hiện ở lần mở app đầu tiên (cold start — trường hợp đó do
splash lo, xem `SplashViewModel`). Cùng tôn trọng đồng ý người dùng, khoảng cách tối thiểu giữa
các quảng cáo toàn màn hình, và tự tắt khi premium/công tắc quảng cáo từ xa — giống hệt cách
Interstitial hiện có đang tôn trọng các điều kiện này.

## Phạm vi thay đổi

- `app/src/main/java/com/wz/base/core/ads/AdGateway.kt` — thêm `loadAppOpen(placementId)` và
  `showAppOpen(activity, placementId, onClose)`.
- `app/src/main/java/com/wz/base/core/ads/AdFlowGateway.kt` — implement 2 method trên, gọi
  `AdFlow.appOpen(placementId)`, cùng gate `shouldServe()` như `loadInterstitial`/
  `showInterstitial` hiện có.
- `app/src/main/java/com/wz/base/core/ads/AppOpenForegroundController.kt` — file mới, bộ điều
  phối cold-start-vs-quay-lại-nền (chi tiết ở "Ghi chú kỹ thuật").
- `app/src/main/java/com/wz/base/app/WzBaseApplication.kt` — khởi động
  `AppOpenForegroundController` trong `onCreate()`.
- `app/src/main/java/com/wz/base/feature/splash/SplashViewModel.kt` — gọi thêm
  `adGateway.loadAppOpen(AdPlacements.APP_OPEN)` ở đúng chỗ đang gọi `loadInterstitial` cho 2
  placement kia (sau `awaitConsent()`), để App Open có ad sẵn sàng sớm nhất có thể.
- `app/src/test/java/com/wz/base/feature/splash/FakeAdGateway.kt` — thêm fake implementation cho
  2 method mới trên `AdGateway` (bắt buộc, nếu không toàn bộ test hiện có không compile được).
- File test mới cho `AppOpenForegroundController`.

Không đổi `AdShowGaps`/`ShowIntervalApplier`/`AdShowIntervalKeys` (đã có sẵn field
`appOpenAfterAppOpen`/`interstitialAfterAppOpen`/`appOpenAfterInterstitial`, dùng nguyên trạng).
Không dùng `AppOpenPlacementScope.autoShowOnForeground` của thư viện (xem lý do ở `plan.md` mục
"Phạm vi kỹ thuật").

## Tiêu chí hoàn thành

- [ ] Lần mở app đầu tiên (cold start): App Open không được kích hoạt hiển thị (dù đã sẵn sàng)
      — chỉ luồng splash mới có thể hiện quảng cáo.
- [ ] Sau cold start, khi app bị đưa xuống nền (process rời foreground) rồi quay lại foreground:
      nếu App Open đã sẵn sàng (`canShow == true` — đã tính cả khoảng cách tối thiểu, không đè
      lên full-screen ad khác đang hiện), quảng cáo App Open được hiện trước khi người dùng thấy
      lại nội dung app.
- [ ] Chuyển giữa 2 Activity trong cùng app (app luôn ở foreground) KHÔNG được coi là "quay lại từ
      nền" — không kích hoạt App Open.
- [ ] Nếu người dùng đang premium, hoặc công tắc quảng cáo từ xa đang tắt, App Open không được
      tải hoặc hiện (tái dùng đúng `AdFlowGateway.shouldServe()`).
- [ ] Unit test cho `AppOpenForegroundController` (hoặc phần logic cold-start-vs-resume tách được
      khỏi Android lifecycle để test), dùng `FakeAdGateway` mở rộng, cover: cold start không
      show; resume sau khi có ít nhất 1 lần background trước đó thì show qua `adGateway`.
- [ ] `SplashViewModelTest` vẫn pass sau khi `FakeAdGateway` được mở rộng.
- [ ] `./gradlew testDebugUnitTest` xanh, không phát sinh fail mới so với trước task (baseline:
      ghi rõ trong Developer Notes nếu có fail có sẵn từ trước).

## Verification

- `./gradlew testDebugUnitTest`
- `./gradlew ktlintCheck detekt`

## Ghi chú kỹ thuật

- **Bắt buộc:** `AdGateway.showAppOpen` phải gọi `shouldServe()` giống hệt `showInterstitial`
  (nếu không được phép serve, gọi `onClose()` ngay và return) — giữ đúng bất biến "mọi loại
  quảng cáo đều tôn trọng premium/remote kill-switch qua cùng 1 signal".
- **Bắt buộc:** không dùng `autoShowOnForeground = true` trong `initializeAdFlow()` cho placement
  `AdPlacements.APP_OPEN` (giữ mặc định `false`) — bộ điều phối ở task này thay thế hoàn toàn cơ
  chế tự động của thư viện.
- Gợi ý thiết kế `AppOpenForegroundController` (áp dụng nếu không có lý do tốt hơn):
  - `DefaultLifecycleObserver` đăng ký trên `ProcessLifecycleOwner.get().lifecycle` — phát hiện
    đúng cấp độ "app vào/rời foreground" (không phải per-Activity).
  - `Application.ActivityLifecycleCallbacks` để biết Activity nào đang resumed (cần 1 `Activity`
    cụ thể để gọi `AdGateway.showAppOpen(activity, ...)`- theo đúng cách
    `AppOpenForegroundObserver` nội bộ của thư viện `adflow` làm (xem
    `adflow-core/.../fullscreen/AppOpenForegroundObserver.kt` trong repo `adflow-android` cạnh
    project này — có thể tham khảo cấu trúc, không import trực tiếp vì nó là `internal`).
  - 1 cờ nội bộ kiểu `hasBackgroundedOnce: Boolean` (mặc định `false`): mỗi lần
    `ProcessLifecycleOwner` báo `onStop` (app rời foreground) thì set `true`; mỗi lần báo
    `onStart` (app vào foreground) thì chỉ gọi `adGateway.showAppOpen(...)` nếu
    `hasBackgroundedOnce == true`. Cách này tách hẳn khỏi thứ tự đăng ký observer của thư viện —
    không phụ thuộc timing của `autoShowOnForeground`.
  - Load lại App Open sau khi hiện xong: `preload` mặc định `true` (xem `BasePlacementScope`) nên
    placement tự load lại sau khi 1 ad bị tiêu thụ — không cần tự gọi `loadAppOpen` lặp lại trong
    controller, chỉ cần gọi 1 lần lúc splash (đã thêm ở trên) cho lượt đầu tiên.
- `FakeAdGateway` mở rộng: thêm `loads`/`showCalls` tương tự interstitial cho App Open (có thể
  tái dùng chung `Map<String, Int>` theo `placementId` đã có, không cần biến riêng).

## Developer Notes

### Đã thay đổi

- Mở rộng `AdGateway` và `AdFlowGateway` với preload/show App Open; cả hai đường đi đều dùng
  `shouldServe()`, gọi `onClose` ngay khi bị chặn hoặc chưa sẵn sàng.
- Thêm `AppOpenForegroundController` dùng process lifecycle và activity lifecycle: bỏ qua cold
  start, chỉ show sau khi process đã background rồi foreground, và giữ Activity hiện tại để tránh
  race thứ tự callback.
- Đăng ký controller trong `WzBaseApplication`, preload App Open sau consent trong
  `SplashViewModel`, đồng thời cập nhật `FakeAdGateway` và test splash.

### Đã kiểm chứng

- `./gradlew testDebugUnitTest --tests com.wz.base.core.ads.AppOpenForegroundControllerTest
  --tests com.wz.base.feature.splash.SplashViewModelTest` — pass.
- TDD RED đã được xác nhận trước implementation: test mới fail do chưa có controller/API; sau đó
  GREEN với các case cold start, resume sau background, chuyển Activity và preload sau consent.
- `./gradlew testDebugUnitTest` — chưa hoàn tất do baseline failure
  `BillingRepositoryImplTest > canceled purchase emits cancel event` với
  `UncompletedCoroutinesError` tại `TestBuilders.kt:353`; lệnh bị timeout sau khi báo failure.
- `./gradlew ktlintCheck detekt` — detekt và main-source ktlint pass, nhưng test-source ktlint
  fail tại các file có sẵn `AppModuleTest.kt` và `BillingRepositoryImplTest.kt`; không có lỗi được
  báo trong các file task này.

### Deviation / vấn đề còn lại (nếu có)

- Không có deviation trong phạm vi task. Hai lỗi verification diện rộng nêu trên thuộc baseline
  ngoài các file đã thay đổi của task.

## Review Feedback
