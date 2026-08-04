# WzAndroidBase — Hybrid Base App Architecture Design Spec

- **Ngày**: 2026-08-04
- **Trạng thái**: Approved (v2 — thay thế spec `2026-08-03-android-base-architecture-design.md` đã xoá)
- **Loại tài liệu**: Spec-driven-development design spec (mô tả kiến trúc mục tiêu, chưa phải implementation plan)
- **Repo**: `/home/nam/projects/WzAndroidBase`

## 1. Bối cảnh & mục tiêu

Spec v1 mô tả một *architecture template* thuần: chỉ có seam + convention, app chỉ là showcase tối giản. Sau khi triển khai xong toàn bộ `:core:*` (xem §2), rút ra nhận xét: **seam không đủ để người dùng thấy giá trị** — để một app mới "chạy được ngay" vẫn phải tự dựng Settings, paywall, onboarding, remote config, force-update... từ con số 0.

Spec v2 pivot sang **hybrid base app**:

1. **Template kiến trúc** — giữ nguyên nền `:core:*` đã xây (đúng triết lý v1: ranh giới module, convention, DI, testing).
2. **Battery-included starter** — `:app` trở thành một app mẫu **chạy được ngay** với các màn hình/tiện ích dùng chung thật: Home, Settings (dark mode/locale), Onboarding, Paywall + Restore, ads thật, force-update dialog, rate/share/feedback, remote-config kill-switch, analytics/crash seam.

**Nguyên tắc cốt lõi: default-first.** Mọi tính năng trong base có default hoạt động được ngay (không yêu cầu app kế thừa phải có server/SDK/backend). App mới chỉ việc: đổi nội dung → đổi config (ad unit ID, product ID, store URL...) → chạy. Với mọi thứ cần nguồn ngoài (remote config server, entitlement server, SDK vendor...), base chỉ cung cấp **seam + default no-op**, app bật khi có thật.

**Hai góc "tiện lợi cho người dùng":**
- *Người dùng cuối*: UX nhất quán, chuẩn hoá (Settings, paywall, onboarding, dialog cập nhật...) — dùng app nào cũng quen.
- *Nhà phát triển*: ít boilerplate, "đổi nội dung là xong", seam sạch để override từng phần.

Nguồn tham khảo gốc: project `m69-iptv` (không copy nguyên xi — đã phân tích và sửa anti-pattern, xem v1), cộng với toàn bộ bài học từ quá trình triển khai v1 trên `master`.

## 2. Giữ lại từ code hiện tại (nền tảng — không viết lại)

Toàn bộ `:core:*` dưới đây đã xây, đã review chất lượng, đã có test — spec v2 **kế thừa nguyên trạng**, không thiết kế lại. Chỉ bổ sung các gap còn thiếu được liệt kê rõ ở từng phần (§4–§13).

| Module | Nội dung đã có |
|---|---|
| `:core:common` | `UiState<T>`, `AppError`, `UiEvent`, `BaseViewModel` (Channel events), `Navigator`/`NavTarget`, `Logger`/`LogcatLogger`, `DispatcherProvider`, `ConnectivityMonitor` (seam), `LocaleProvider` (seam, chưa có consumer), `PremiumGate`/`AllowAllPremiumGate`, `@ApplicationScope` qualifier, `di/CommonModule`. |
| `:core:network` | Retrofit + OkHttp + kotlinx.serialization, `safeApiCall`, `TokenProvider`/`AuthInterceptor`, `NetworkFactory`, `NetworkMonitor`/`NetworkAvailabilityTracker`, `NetworkConfig`, `di/NetworkModule`. |
| `:core:datastore` | `PreferencesStore` (typed key-value, `observe`/`set`/`remove`), `DataStoreConfig`, `di/DataStoreModule`. |
| `:core:ui` | `BaseActivity`/`BaseFragment` (2-tier, insets, `collectEvents`, `showLoading`), `ConnectivityDelegate`, `PermissionDelegate`, `BindingListAdapter`. Thiếu `LocaleDelegate`. |
| `:core:designsystem` | `AppTheme(darkTheme: Boolean = isSystemInDarkTheme())`, `ScreenScaffold`, `collectAsUiState()`, `EventEffect()`, `Feedback.kt` (`LoadingIndicator`, `LoadingOverlay`, `ErrorState`, `ConfirmDialog`). |
| `:core:ads` | `AdGatedNavigator` (có crash-guard), `di/AdsModule` (`@BindsOptionalOf PremiumGate`). **Thiếu `AdGateway` seam** — xem §4. |
| `:core:billing` | `EntitlementRepository`/`EntitlementState`/`BillingProductConfig`, `EntitlementRepositoryImpl` (implement cả `EntitlementRepository` lẫn `PremiumGate`), `di/BillingModule`, wrap `billing-library` (git submodule). Known limitation: `billing_library` huỷ `BillingResult` → cần fix upstream (roadmap Phase 4). |
| `:core:testing` | `MainDispatcherRule`, `FakeNavigator`, `FakeEntitlementRepository`. Thiếu `FakeAdGateway`, Hilt test-runner base — xem §13. |
| `:app` | `WzBaseApplication` (Hilt, `AdFlow.initialize`, `entitlementRepository.connect()`), `di/CoreConfigurationModule`, `di/ShowcaseModule`, `feature/showcase` (`ViewShowcaseActivity`, `ComposeShowcaseActivity`, `ShowcaseViewModel`). `ViewShowcaseActivity` chưa dùng Hilt nhất quán (gap I3). |

**Quy tắc phụ thuộc bất biến (giữ từ v1)**: `:core:ui` và `:core:designsystem` không bao giờ phụ thuộc `:core:ads`, `:core:billing`, `:core:network`, `:core:database`. Các mối quan tâm ads/billing/network là opt-in ở cấp màn hình qua delegate/Hilt. Chỉ `:app` (composition root) biết tất cả module.

## 3. Cấu trúc module v2

Namespace module thư viện: `com.wavez.base.<module>`. App: `com.wavez.wzandroidbase`.

```
core:common ← core:testing
core:common ← core:network, core:datastore
core:common ← core:ui, core:designsystem
core:common ← core:ads, core:billing
core:common ← core:analytics, core:remote-config, core:update
app ← (tất cả ở trên) + billing-library
```

| Module | Vai trò (mới nếu có) |
|---|---|
| `:core:analytics` | **Mới.** Seam `AnalyticsTracker` (trackEvent) + default `NoOpAnalyticsTracker` + Hilt binding optional. Không phụ thuộc SDK vendor. Xem §10. |
| `:core:remote-config` | **Mới.** Seam `RemoteConfig` (suspend fetch + snapshot đồng bộ) + default allow + use case đầu: ads kill-switch. Không phụ thuộc SDK vendor. Xem §9. |
| `:core:update` | **Mới.** Seam `UpdateChecker` + `UpdateConfig` + `UpdateInfo`. Dialog cập nhật đặt ở `:core:designsystem` (composable) / `:core:ui` (view). Xem §11. |
| `:core:ads` | Giữ + **hoàn thiện `AdGateway` seam** (§4). |
| `:core:billing` | Giữ. Paywall UI nằm ở `:app`, không phải ở đây. |
| `:app` | **Mở rộng**: composition root + feature màn hình thật: `feature/home`, `feature/settings`, `feature/onboarding`, `feature/paywall` (kế thừa `feature/showcase`). |
| `:ads-compose` | Optional, chưa build — wrapper Compose cho banner/native quanh `:core:ads` + `:core:designsystem`. Roadmap Phase 4. |
| `:core:database` | Chưa cấp thiết — ngoài phạm vi base v2 (xem §14). |

**Package theo layer trong core, theo feature trong app** (giữ v1): `com.wavez.base.<module>.di` cho Hilt module; `com.wavez.wzandroidbase.feature.<name>.{ui,viewmodel,di}`.

## 4. Ads — first-class (`:core:ads`)

Adflow đã tự lo orchestration/state/retry/consent — base không viết lại logic ads, chỉ chuẩn hoá seam và cách gọi.

### 4.1 `AdGateway` seam (hoàn thiện gap I4)

```kotlin
package com.wavez.base.ads

import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.fullscreen.RewardedAd
import com.adflow.core.native.NativeAdController

interface AdGateway {
    fun interstitial(placementId: String): InterstitialAd
    fun rewarded(placementId: String): RewardedAd
    fun appOpen(placementId: String): AppOpenAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
}

/** Pass-through 1 dòng tới [AdFlow] static thật. */
class AdFlowGateway : AdGateway {
    override fun interstitial(placementId: String) = AdFlow.interstitial(placementId)
    override fun rewarded(placementId: String) = AdFlow.rewarded(placementId)
    override fun appOpen(placementId: String) = AdFlow.appOpen(placementId)
    override fun banner(placementId: String) = AdFlow.banner(placementId)
    override fun native(placementId: String) = AdFlow.native(placementId)
}
```

- Consumer chỉ phụ thuộc `AdGateway`, không bao giờ gọi `AdFlow` trực tiếp.
- Hilt: `:core:ads` bind `@Binds @Singleton AdFlowGateway → AdGateway` (module `di/AdsModule` hiện có, bổ sung binding cứng — đây là nguồn sự thật adflow, không xung đột như `PremiumGate`).
- `FakeAdGateway` đặt ở `:core:testing` (§13).

### 4.2 `AdGatedNavigator` dùng `AdGateway`

Refactor `AdGatedNavigator(delegate, activity, placementId, interstitialForPlacement)` → `AdGatedNavigator(delegate, adGateway, placementId)`, giữ nguyên crash-guard hiện có (placement chưa đăng ký → `continueNavigation()`), giữ luồng `show()` + `FullScreenCallback` hiện tại (đã test, không đổi hành vi). Chỉ hỗ trợ interstitial cho điều hướng — đúng nhu cầu thực.

### 4.3 Kill-switch qua `RemoteConfig` (compose tại call site)

Không nhét remote config vào `PremiumGate` (God-class anti-pattern — mỗi điều kiện là 1 gate riêng). Call site ở `:app`:

```kotlin
loadWhen { !premiumGate.isPremiumBlocking() && remoteConfig.isAdsEnabled() }
showWhen { !premiumGate.isPremiumBlocking() && remoteConfig.isAdsEnabled() }
```

### 4.4 Banner/native slot

- Màn hình View: dùng thẳng `AdFlowBannerView`/`AdFlowNativeAdView` trong XML với `app:adflowPlacementId` (adflow tự quản lý).
- Màn hình Compose: wrapper `:ads-compose` (roadmap Phase 4). Không màn hình nào giả định `R.id` container có sẵn (sửa anti-pattern v1 §2.2 #6).

### 4.5 Cấu hình placement per-app

`AdFlow.initialize {}` gọi 1 lần ở `WzBaseApplication.onCreate()`. Ad unit ID thật luôn nằm trong khối initialize của từng app — không hardcode trong `:core:ads`.

## 5. Billing & Paywall (`:core:billing` + `:app`)

Giữ nguyên `:core:billing` (đã review). `PremiumGate` là nguồn sự thật chung cho cả ads (§4.3) lẫn UI paywall.

**Paywall UI ở `:app`** (`feature/paywall`):
- Màn hình paywall hiển thị sản phẩm premium (product ID từ `BillingProductConfig`), trạng thái theo `EntitlementRepository.state` (`Unknown`/`Free`/`Premium`).
- Nút "Restore purchases" gọi `entitlementRepository.restore()`.
- Nút mua gọi `entitlementRepository.purchase(activity, productId)`.
- Sau khi mua/restore thành công → `state` đổi → navigator điều hướng (hoặc đóng paywall).
- Paywall tự ẩn khi user đã premium (`state is Premium`).

**Known limitation (roadmap Phase 4)**: `billing_library` huỷ `BillingResult` khi query purchases → query lỗi tạm thời bị coi là "không có gì". Cách sửa đúng: sửa `billing_library` upstream để không discard `BillingResult` (submodule, pattern như commit `6fe5d8f` đã làm), rồi quyết định fail-open/fail-closed trong `applyPurchases()`.

## 6. Settings (`feature/settings`)

### 6.1 `SettingsRepository` (DataStore)

App-level repository wrap `PreferencesStore` (cơ chế generic đã có), key đặt riêng cho app (`themeMode`, `localeTag`, `onboardingSeen`...). Quy tắc: `:core:datastore` chỉ cung cấp cơ chế, key app-specific nằm ở tầng app/repository.

```kotlin
enum class ThemeMode { System, Light, Dark }

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val localeTag: StateFlow<String?>
    val onboardingSeen: StateFlow<Boolean>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLocale(tag: String?)
    suspend fun setOnboardingSeen()
}
```

### 6.2 Dark mode

`AppTheme(darkTheme = themeMode.resolve())` với `ThemeMode.System` → `isSystemInDarkTheme()` (mặc định, đúng thiết kế `AppTheme` hiện tại). `ThemeMode.System` là default — người dùng không đụng vào vẫn theo hệ thống.

### 6.3 Locale (`LocaleDelegate`)

Giờ có lý do thật để triển khai (từng bị hoãn):
- `LocaleProvider` seam đã có ở `:core:common` — `:app` cung cấp binding trả về `SettingsRepository.localeTag`.
- `LocaleDelegate` ở `:core:ui`: dùng trong `attachBaseContext` để áp locale trước khi dựng view; lấy `LocaleProvider` qua Hilt `@EntryPoint` (đúng pattern `@EntryPoint` từ m69, spec v1 §10 — giờ mới dùng thật).
- Khi đổi locale trong Settings → áp lại context → Activity `recreate()` (hoặc restart app cho đơn giản, quyết định ở plan).
- Nội dung string đa ngôn ngữ thật là việc của từng app; base chỉ cung cấp cơ chế.

### 6.4 UI

Màn hình Settings dùng composable của `:core:designsystem` (`ScreenScaffold`, `AppTheme`, `Feedback`). Dark mode + locale + "Giới thiệu/Đánh giá" + "Gửi phản hồi" + "Kiểm tra cập nhật" (trigger force-update check, §11) là các mục mẫu.

## 7. Onboarding (`feature/onboarding`)

- Cờ `onboardingSeen` trong `SettingsRepository` (DataStore).
- Lần chạy đầu (`!onboardingSeen`) → navigator điều hướng tới Onboarding; xem xong → `setOnboardingSeen()` → về Home.
- Có nút "Bỏ qua" để xem bỏ onboarding luôn.
- Điều hướng kiểm tra ở điểm khởi động: `WzBaseApplication`/activity launcher đọc snapshot `onboardingSeen` và quyết định màn hình đầu tiên. Nội dung cụ thể (số trang, string) là của từng app — base chỉ cung cấp khung + màn hình mẫu 1 trang.

## 8. Remote config (`:core:remote-config`)

```kotlin
interface RemoteConfig {
    /** Fetch từ server; trên lỗi giữ nguyên snapshot cũ. */
    suspend fun refresh()
    /** Giá trị đồng bộ đọc nhanh, default khi chưa fetch xong. */
    fun isAdsEnabled(): Boolean
}
```

- Default: `NoOpRemoteConfig` — `isAdsEnabled()` trả `true`, `refresh()` no-op. App có backend thật tự bind implementation (Firebase Remote Config, tự build server, v.v.).
- Snapshot cache trong memory (pattern giống `PremiumGate` cache) — không chặn main thread.
- Use case đầu: ads kill-switch (§4.3). Mở rộng sau: các flag khác, nhưng **không** phình interface thành God class — thêm phương thức theo nhu cầu thật.

## 9. Analytics & Crash (`:core:analytics`)

```kotlin
interface AnalyticsTracker {
    fun trackEvent(name: String, params: Map<String, Any?> = emptyMap())
}
```

- Default `NoOpAnalyticsTracker`.
- Vendor binding qua Hilt `@BindsOptionalOf` (đúng pattern `AdjustIapTracker` trong `:core:billing`) — base không phụ thuộc Firebase/Adjust.
- **Crash**: không tạo interface riêng — tận dụng `Logger` seam (`:core:common`) làm sink: app nào cần Crashlytics tự bind `Logger` implementation forward tới Crashlytics (`LogcatLogger` là default). Ghi rõ trong convention.

## 10. Force update (`:core:update` + `:core:designsystem`)

```kotlin
data class UpdateInfo(
    val latestVersionCode: Int,
    val minVersionCode: Int,   // < minVersionCode → bắt buộc cập nhật
)

interface UpdateChecker {
    suspend fun checkCurrentVersion(): UpdateInfo?
}
```

- Default `NoOpUpdateChecker` trả `null` ("không cần cập nhật") — **force update mặc định tắt**, app bật khi có backend.
- `UpdateConfig` (store URL, version hiện tại...) cấu hình ở `:app`.
- Dialog: `UpdateDialog` composable trong `:core:designsystem` (bản View tuỳ nhu cầu), trigger kiểm tra khi app lên foreground (hoặc nút trong Settings §6.4). Mandatory → không cho đóng; optional → cho đóng.

## 11. Rate / Share / Feedback

Utils đặt ở `:core:common` (logic thuần) + `:core:ui` (nơi cần Activity/Context):

- **Rate**: mở Play Store page qua `Intent(Intent.ACTION_VIEW, Uri.parse(playStoreUrl))`.
- **Share**: `Intent.createChooser` chia sẻ text/link.
- **Feedback**: email intent tới địa chỉ cấu hình.
- Không hiện dialog đánh giá (rate-dialog chính sách mỗi app khác nhau) — chỉ cung cấp intent; nút bấm đặt trong Settings mẫu.

## 12. Convention

Giữ toàn bộ v1 + bổ sung:

- Namespace `com.wavez.base.<module>`; `di` sub-package cho Hilt module; 1 Hilt module / 1 concern / 1 Gradle module.
- Scoping: `@Singleton` cho service có state toàn app (`NetworkMonitor`, `EntitlementRepository`, `AdGateway`, `RemoteConfig`, `AnalyticsTracker`, `SettingsRepository`); `@ActivityScoped` cho `Navigator`/AdGatedNavigator.
- `@ApplicationScope` qualifier (`:core:common`) cho `CoroutineScope` app-wide (đã có).
- `@EntryPoint`: cách duy nhất để chạm Hilt singleton ngoài injection — dùng cho `LocaleDelegate.attachBaseContext` (§6.3).
- **Convention plugin roadmap** (gap I11): hiện chỉ có `wzbase.android.library`. Bổ sung `wzbase.android.hilt` (alias `hilt.android` + `ksp` + deps `hilt-android`/`hilt-compiler`) và `wzbase.android.library.compose` (plugin compose + `buildFeatures.compose` + BOM/ui/foundation/material3). `wzbase.android.room` khi `:core:database` được build.
- SDK & ngôn ngữ: `compileSdk 37`, `minSdk 24`, target 17 (Java/Kotlin).

## 13. Testing convention

Giữ v1 (`MainDispatcherRule`, Turbine, fake qua interface) + bổ sung:

- **`FakeAdGateway`** ở `:core:testing` (implement `AdGateway`, cho phép test set trạng thái ad) — thay thế fake tay trong `AdGatedNavigatorTest`, dùng chung cho mọi consumer.
- **Hilt test-runner base**: `HiltTestApplication` + `AndroidJUnitRunner` tuỳ biến (`newApplication` trả `HiltTestApplication`), dùng `@UninstallModules` thay `AdsModule`/`BillingModule`/`RemoteConfigModule` bằng test double khi cần.
- Bổ sung test cho: `:core:ui` (`ConnectivityDelegate`, `BindingListAdapter`...), `:core:designsystem` (`ScreenScaffold`, `EventEffect` đã có test logic), `SettingsRepository`, paywall ViewModel, `AdGatedNavigator` (qua `FakeAdGateway`).
- Instrumentation: Espresso cho View, `createAndroidComposeRule` cho Compose (đã có tiền lệ ở `:app` showcase).

## 14. Non-goals (explicitly out of scope)

- Backend thật: remote config server, entitlement/validation server, update-check server — base chỉ có seam, app tự nối.
- SDK vendor cụ thể: Firebase (Analytics/Crashlytics/RemoteConfig), Adjust (ngoài optional `AdjustIapTracker`), v.v.
- Feature nghiệp vụ ngoài showcase (Home thật, Player, Chat...) — `:app` là base app mẫu, không phải app hoàn chỉnh cho 1 nghiệp vụ.
- `:core:database` (Room) — chưa cấp thiết, khi cần build theo convention `wzbase.android.room`.
- UI paywall/onboarding/settings có thiết kế đồ hoạ cụ thể của từng app — base cung cấp mẫu tối giản hoạt động được.
- Deep-link/push-notification handler — chỉ có seam `Navigator`/`NavTarget` để handler tương lai dùng.

## 15. Roadmap triển khai

Thứ tự thực hiện (mỗi phase = 1 plan riêng, subagent-driven: worktree + TDD + review từng task + review toàn nhánh + merge master):

- **Phase 0 — Hoàn thiện nền tảng (gap backlog I4/I3/I6/I8/I11)**:
  - `AdGateway` seam + `AdFlowGateway` + Hilt binding + refactor `AdGatedNavigator` + `FakeAdGateway` + cập nhật test.
  - I3: `ViewShowcaseActivity` dùng Hilt nhất quán.
  - I6/I8: test cho `:core:ui`/`:core:designsystem`, Hilt test-runner base.
  - I11: convention plugin `wzbase.android.hilt`, `wzbase.android.library.compose`.
  - Minor NF-5/6/7/8.
- **Phase 1 — App-level cơ bản**: `SettingsRepository` + `feature/settings` (dark mode, locale, rate/share/feedback) + `LocaleDelegate` + `feature/onboarding`.
- **Phase 2 — Paywall**: `feature/paywall` + Restore + điều hướng premium.
- **Phase 3 — Seam mới**: `:core:remote-config` (ads kill-switch + wiring vào `loadWhen`/`showWhen`), `:core:analytics`, `:core:update` + `UpdateDialog` + trigger.
- **Phase 4 — Mở rộng**: `:ads-compose` (banner/native Compose wrapper), fix `billing_library` upstream (BillingResult), các Minor còn lại.
