# Kế hoạch: Phase 0 — Hoàn thiện nền tảng (I4/I3/I6/I8/I11 + Minor NF-5/6/7/8)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

## Context

Đây là Phase 0 của roadmap spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md` §15). Spec v2 pivot từ "architecture template" sang **hybrid base app**; `:core:*` hiện tại được kế thừa nguyên trạng làm nền tảng. Phase 0 dọn toàn bộ gap chất lượng còn lại của nền tảng trước khi xây app-level (Phase 1: Settings/Onboarding, Phase 2: Paywall, ...). Nội dung Phase 0 = các mục Important/Minor trong `docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md`:

- **I4 (phần còn lại)** — `AdGateway` seam đầy đủ: interface `AdGateway`, `AdFlowGateway`, `FakeAdGateway`, Hilt binding, refactor `AdGatedNavigator` (hiện default gọi thẳng `AdFlow::interstitial`, đã có crash-guard).
- **I3** — `ViewShowcaseActivity` dùng Hilt DI nhất quán với `ComposeShowcaseActivity`.
- **I6/I8** — test cho `:core:ui`/`:core:designsystem`, hoàn thiện `:core:testing` (`FakeAdGateway`, Hilt test-runner base).
- **I11** — convention plugin `wzbase.android.hilt`, `wzbase.android.library.compose` + migrate các module sang dùng.
- **Minor NF-5/6/7/8** — network-monitor reset, inset RTL, foundation-layout dep, datastore IOException/EventEffect test cleanup.

Thứ tự task theo phụ thuộc: I4 (task 1–4) trước vì I3 phụ thuộc `ShowcaseModule`; các NF độc lập làm bất cứ lúc nào; I11 độc lập (gộp về cuối để không đụng build trong lúc đang làm task khác); I6/I8 (Hilt test runner + test ui/designsystem) làm sau khi I4 xong (cần `FakeAdGateway`).

## API adflow thật (đã đọc từ sources v1.0.0-alpha05 — dùng làm chuẩn signature)

```kotlin
object AdFlow {
    fun interstitial(placementId: String): InterstitialAd
    fun appOpen(placementId: String): AppOpenAd
    fun rewarded(placementId: String): RewardedAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
    // Các hàm trên throw error("AdFlow.initialize() chưa được gọi") hoặc lỗi placement chưa đăng ký
    // nếu chưa init / placement không tồn tại — chính là lý do AdGatedNavigator cần crash-guard.
}

interface FullScreenAd {                 // cha của Interstitial/AppOpen/Rewarded
    val placementId: String
    val state: StateFlow<AdState>
    val isReady: Boolean
    val canShow: Boolean
    fun load()
    fun addListener(listener: AdListener)
    fun removeListener(listener: AdListener)
}
interface InterstitialAd : FullScreenAd { fun show(activity: Activity, callback: FullScreenCallback = FullScreenCallback.EMPTY) }
interface AppOpenAd : FullScreenAd       { fun show(activity: Activity, callback: FullScreenCallback = FullScreenCallback.EMPTY) }
interface RewardedAd : FullScreenAd {
    fun show(activity: Activity, callback: RewardedAdCallback)
    fun show(activity: Activity, onReward: (RewardItem) -> Unit)  // default impl
}
interface RewardedAdCallback : FullScreenCallback { fun onUserEarnedReward(reward: RewardItem) }
data class RewardItem(val amount: Int, val type: String)

interface BannerAdController { val placementId: String; val state: StateFlow<AdState>; fun load(); fun addListener(l: AdListener); fun removeListener(l: AdListener) }
interface NativeAdController  { val placementId: String; val state: StateFlow<AdState>; fun load(); fun reload(); fun addListener(l: AdListener); fun removeListener(l: AdListener) }

interface FullScreenCallback {           // tất cả method có default body rỗng
    fun onAdShowed() {}
    fun onAdDismissed() {}
    fun onAdFailedToShow(error: AdFlowError) {}
    fun onAdBlocked(reason: BlockReason) {}
    fun onAdImpression() {}
    fun onAdClicked() {}
    companion object { val EMPTY: FullScreenCallback = object : FullScreenCallback {} }
}

sealed interface AdState {                // Idle / Loading / Loaded(loadedAtMs) / Failed(error, willRetry, nextRetryDelayMs) / Showing
    data object Idle : AdState
    data object Loading : AdState
    data class Loaded(val loadedAtMs: Long) : AdState
    data class Failed(val error: AdFlowError, val willRetry: Boolean, val nextRetryDelayMs: Long?) : AdState
    data object Showing : AdState
}
```

`AdFlow.resetForTesting()` tồn tại — CHỈ dùng trong test, không dùng trong code app.

## Global Constraints

- `compileSdk = 37`, `minSdk = 24`, Java/Kotlin 17, dùng `id("wzbase.android.library")`.
- `:core:ui`/`:core:designsystem` **không bao giờ** phụ thuộc `:core:ads`/`:core:billing`/`:core:network` (quy tắc bất biến spec v2 §2). `:core:testing` là ngoại lệ — nó phụ thuộc được tất cả để cung cấp fake.
- Types của adflow xuất hiện trong signature công khai của `AdGateway` → `:core:ads` đã `api(libs.adflow.admob)` (đúng). `:core:testing` implement `AdGateway` → `api(project(":core:ads"))` (đúng bug class `implementation` vs `api` — xem tiền lệ `core/testing` đã `api(project(":core:billing"))`).
- Test-first (TDD) như các plan trước; `MainDispatcherRule`/Turbine cho StateFlow/Channel.
- Không đổi hành vi sản phẩm ngoài phạm vi: `AdGatedNavigator` giữ nguyên luồng `show()` + callback (chỉ đổi nguồn seam), NF-5/6/7/8 chỉ sửa đúng vấn đề được flag.

## Not covered by this plan (để cho plan sau)

- Phase 1: `SettingsRepository`, `feature/settings`, `LocaleDelegate`, `feature/onboarding`.
- Phase 2: `feature/paywall` + Restore UI.
- Phase 3: `:core:remote-config`, `:core:analytics`, `:core:update`.
- Phase 4: `:ads-compose`, fix `billing_library` upstream (BillingResult).
- `:core:database`.

---

### Task 1: `AdGateway` + `AdFlowGateway` (I4 — khung seam)

**Files:**
- Create: `core/ads/src/main/java/com/wavez/base/ads/AdGateway.kt`

```kotlin
package com.wavez.base.ads

import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.fullscreen.RewardedAd
import com.adflow.core.nativead.NativeAdController

/**
 * Seam cho toàn bộ ad format của adflow. Consumer chỉ phụ thuộc interface này, không bao giờ
 * gọi [AdFlow] trực tiếp — cho phép FakeAdGateway trong unit test (`:core:testing`).
 */
interface AdGateway {
    fun interstitial(placementId: String): InterstitialAd
    fun rewarded(placementId: String): RewardedAd
    fun appOpen(placementId: String): AppOpenAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
}

/** Pass-through 1 dòng tới [AdFlow] static thật (source of truth adflow). */
class AdFlowGateway : AdGateway {
    override fun interstitial(placementId: String) = AdFlow.interstitial(placementId)
    override fun rewarded(placementId: String) = AdFlow.rewarded(placementId)
    override fun appOpen(placementId: String) = AdFlow.appOpen(placementId)
    override fun banner(placementId: String) = AdFlow.banner(placementId)
    override fun native(placementId: String) = AdFlow.native(placementId)
}
```

**Test:** không có test đơn vị cho pass-through (mỗi hàm 1 dòng, không logic) — đúng chuẩn plan trước. `AdFlowGateway` được verify gián tiếp qua `:app` wiring (task 4) và là seam ổn định.

**Verify:** `./gradlew :core:ads:compileDebugKotlin` xanh (interface khớp signature adflow thật).

---

### Task 2: `FakeAdGateway` (I4 + I6/I8 — `:core:testing`)

**Files:**
- Create: `core/testing/src/main/java/com/wavez/base/testing/FakeAdGateway.kt`
- Modify: `core/testing/build.gradle.kts` — thêm `api(project(":core:ads"))`
- Modify: `core/ads/build.gradle.kts` — thêm `testImplementation(project(":core:testing"))`
- Create: `core/testing/src/test/java/com/wavez/base/testing/FakeAdGatewayTest.kt`

`FakeAdGateway` implement `AdGateway`, phong cách giống `FakeNavigator`/`FakeEntitlementRepository`: cho phép test **điều khiển controller trả về** và **đếm số lần gọi**. Các controller fake nằm cùng file hoặc sub-file trong `:core:testing`:

```kotlin
class FakeAdGateway : AdGateway {
    val interstitialRequests = mutableListOf<String>()
    val rewardedRequests = mutableListOf<String>()
    val appOpenRequests = mutableListOf<String>()
    val bannerRequests = mutableListOf<String>()
    val nativeRequests = mutableListOf<String>()

    var interstitialResult: FakeInterstitialAd = FakeInterstitialAd()
    var rewardedResult: FakeRewardedAd = FakeRewardedAd()
    var appOpenResult: FakeAppOpenAd = FakeAppOpenAd()
    var bannerResult: FakeBannerAdController = FakeBannerAdController()
    var nativeResult: FakeNativeAdController = FakeNativeAdController()

    override fun interstitial(placementId: String) =
        interstitialRequests.add(placementId).let { interstitialResult }
    // ... rewarded / appOpen / banner / native tương tự
}
```

Kèm các controller fake dùng chung (đặt public trong `:core:testing`, dùng được cho cả `AdGatedNavigatorTest` lẫn consumer khác):
- `FakeInterstitialAd`/`FakeAppOpenAd`/`FakeRewardedAd` (implement `FullScreenAd` + `show()`), `FakeRewardedAdCallback`, `FakeBannerAdController`, `FakeNativeAdController`, với:
  - `state: MutableStateFlow<AdState>` public setter,
  - `isReady`/`canShow` settable,
  - `lastShownCallback`/`lastActivity` để test assert,
  - `show(activity, callback)` lưu callback; `onUserEarnedReward(reward)` ghi reward.

Hiện `AdGatedNavigatorTest` đã có sẵn `FakeInterstitialAd` local — sau task 3 sẽ chuyển sang dùng bản chung này.

**Test:** `FakeAdGatewayTest` — mỗi hàm trả về đúng controller + ghi đúng `placementId` (giống pattern `FakeNavigatorTest`/`FakeEntitlementRepositoryTest` đang có).

**Verify:** `./gradlew :core:testing:testDebugUnitTest :core:ads:testDebugUnitTest` xanh.

---

### Task 3: Refactor `AdGatedNavigator` sang dùng `AdGateway` + nối `ShowcaseModule` (I4)

**Files:**
- Modify: `core/ads/src/main/java/com/wavez/base/ads/AdGatedNavigator.kt`
- Modify: `core/ads/src/test/java/com/wavez/base/ads/AdGatedNavigatorTest.kt`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/di/ShowcaseModule.kt`

`AdGatedNavigator` đổi constructor từ `interstitialForPlacement: (String) -> InterstitialAd = AdFlow::interstitial` sang `adGateway: AdGateway`:

```kotlin
class AdGatedNavigator(
    private val delegate: Navigator,
    private val adGateway: AdGateway,
    private val activity: Activity,
    private val placementId: String,
    private val shouldGate: (NavTarget) -> Boolean = { true },
) : Navigator {
    override fun navigate(target: NavTarget) {
        if (!shouldGate(target)) { delegate.navigate(target); return }
        val hasNavigated = AtomicBoolean(false)
        fun continueNavigation() {
            if (hasNavigated.compareAndSet(false, true)) delegate.navigate(target)
        }
        val interstitial = runCatching { adGateway.interstitial(placementId) }.getOrNull()
        if (interstitial == null) { continueNavigation(); return }
        interstitial.show(activity, object : FullScreenCallback {
            override fun onAdDismissed() = continueNavigation()
            override fun onAdFailedToShow(error: AdFlowError) = continueNavigation()
            override fun onAdBlocked(reason: BlockReason) = continueNavigation()
        })
    }
    override fun back() = delegate.back()
}
```

Giữ nguyên crash-guard (`runCatching`) — hành vi sản phẩm không đổi, chỉ đổi nguồn seam.

`ShowcaseModule.kt` — `provideNavigator` inject thêm `AdGateway`:
```kotlin
fun provideNavigator(
    plainNavigator: IntentShowcaseNavigator,
    adGateway: AdGateway,
    @ActivityContext context: Context,
): Navigator = AdGatedNavigator(
    delegate = plainNavigator,
    adGateway = adGateway,
    activity = context as Activity,
    placementId = "showcase_navigation_interstitial",
)
```

**Test:** `AdGatedNavigatorTest` đổi sang dùng `FakeAdGateway` (bỏ `FakeInterstitialAd` local nếu được thay bằng bản chung từ `:core:testing`). Giữ nguyên 2 test hiện có (once-guard; crash-guard khi placement chưa đăng ký) + thêm:
- `adGateway.interstitial` nhận đúng `placementId` truyền vào constructor.
- Các format khác không liên quan `AdGatedNavigator` — không test ở đây.

**Verify:** `./gradlew :core:ads:testDebugUnitTest :app:compileDebugKotlin` xanh.

---

### Task 4: Hilt binding `AdGateway` + verify (I4)

**Files:**
- Modify: `core/ads/src/main/java/com/wavez/base/ads/di/AdsModule.kt`

Giữ nguyên `@BindsOptionalOf bindOptionalPremiumGate(): PremiumGate` (không đụng — `:core:billing` vẫn bind `PremiumGate`), thêm binding cứng cho `AdGateway`:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class AdsModule {
    @BindsOptionalOf
    abstract fun bindOptionalPremiumGate(): PremiumGate

    @Binds
    @Singleton
    abstract fun bindAdGateway(impl: AdFlowGateway): AdGateway
}
```

`AdGateway`/`AdFlowGateway` là nguồn sự thật adflow duy nhất trong app, không module nào khác bind → không xung đột Dagger (khác `PremiumGate` — vốn cố tình optional vì `:core:billing` cũng bind).

**Verify:** `./gradlew :app:hiltJavaCompileDebug` xanh (không `[Dagger/DuplicateBindings]`), `:core:ads:testDebugUnitTest` xanh.

---

### Task 5: I3 — `ViewShowcaseActivity` dùng Hilt DI nhất quán

**Files:**
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/showcase/ui/ViewShowcaseActivity.kt`

Đồng bộ với `ComposeShowcaseActivity`:
- Thêm `@AndroidEntryPoint`; class kế thừa `BaseActivity<ActivityShowcaseViewBinding>`.
- `@Inject lateinit var navigator: Navigator` (binding `ActivityComponent` đã có sẵn ở `ShowcaseModule`).
- `private val viewModel: ShowcaseViewModel by viewModels()` — Hilt tự resolve `@HiltViewModel` (bỏ `ShowcaseViewModelFactory`/`DefaultShowcaseRepository` thủ công).
- Trong `collectEvents`: xử lý **mọi** `NavigateShowcaseEvent` qua `navigator.navigate(event.target)` (không chỉ target `Compose` như hiện tại — sửa luôn hành vi lệch: hiện View bỏ qua target `View`, Compose thì xử lý hết).
- Xoá imports thừa: `ShowcaseViewModelFactory`, `DefaultShowcaseRepository`, `IntentShowcaseNavigator`, `AdGatedNavigator`.

**Files (chỉ đọc để tham chiếu):** `ComposeShowcaseActivity.kt`, `ShowcaseModule.kt`, `ShowcaseViewModel.kt`.

**Verify:**
- `./gradlew :app:assembleDebug` xanh.
- `./gradlew :app:connectedDebugAndroidTest` (hoặc `:app:assembleDebugAndroidTest`) — 2 test Espresso/Compose hiện có của showcase vẫn pass (chúng launch activity thật; Hilt injection chạy qua default runner — sau task 7 sẽ đổi sang HiltTestRunner).

---

### Task 6: NF-5 — `NetworkMonitor` không reset khi background

**Files:**
- Modify: `core/network/src/main/java/com/wavez/base/network/NetworkMonitor.kt`
- Modify: `core/network/src/main/java/com/wavez/base/network/NetworkAvailabilityTracker.kt` (nếu `reset()` không còn dùng)
- Modify: `core/network/src/test/java/com/wavez/base/network/NetworkAvailabilityTrackerTest.kt` (file test duy nhất cho tracker; không có `NetworkMonitorTest`)

Vấn đề: `onStop` gọi `tracker.reset()` → app ở background `isConnected` báo `false` suốt (gây flash "offline" sai khi quay lại foreground; sai hướng dù an toàn).

Fix theo gợi ý NF-5: **không unregister callback khi background** — callback vẫn bám `ConnectivityManager`, state giữ nguyên giá trị thật; `onStart` vẫn `seedInitialState()` đảm bảo trạng thái đúng khi quay lại foreground.

- Bỏ `onStop` override (hoặc giữ `DefaultLifecycleObserver` cho `onStart`).
- Nếu `reset()` không còn caller trong main source → xoá khỏi `NetworkAvailabilityTracker` và bỏ test tương ứng; nếu vẫn được test dùng thì giữ và chú thích.

**Test (TDD, viết trước):** cập nhật/xoá test assert hành vi `onStop` reset; đảm bảo:
- `onStop` không làm đổi `isConnected` (giữ giá trị trước đó).
- `onStart` vẫn seed đúng (offline lúc đăng ký → vẫn `false`; online → `true`).

**Verify:** `./gradlew :core:network:testDebugUnitTest`.

---

### Task 7: NF-6 — inset padding RTL (`paddingStart`/`paddingEnd`)

**Files:**
- Modify: `core/ui/src/main/java/com/wavez/base/ui/BaseActivity.kt`
- Modify: `core/ui/src/main/java/com/wavez/base/ui/BaseFragment.kt`

Vấn đề: `view.setPadding(initialPadding.left + bars.left, ...)` dùng `left/right` tuyệt đối — sai khi layout RTL (mirror). Fix: đọc/lấy padding theo relative:

```kotlin
val initialStart = ViewCompat.getPaddingStart(binding.root)      // thay paddingLeft
val initialEnd = ViewCompat.getPaddingEnd(binding.root)          // thay paddingRight
ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
    val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
    ViewCompat.setPaddingRelative(
        view,
        initialStart + bars.left,
        view.paddingTop + bars.top,
        initialEnd + bars.right,
        view.paddingBottom + bars.bottom,
    )
    insets
}
```

(cùng pattern cho `BaseFragment`; lưu ý đọc `paddingTop/bottom` động thay vì snapshot để không mất padding XML — xem bản hiện tại dùng `initialPadding` snapshot cả 4 cạnh, giữ hành vi top/bottom như cũ nếu không bị flag).

**Test:** đây là code phụ thuộc Android view/insets — không unit test JVM thuần (đúng chuẩn `:core:ui` chưa có test). Verify bằng compile + review, ghi chú trong PR.

**Verify:** `./gradlew :core:ui:compileDebugKotlin`.

---

### Task 8: NF-7 — khai `api` tường minh `foundation-layout` cho `:core:designsystem`

**Files:**
- Modify: `gradle/libs.versions.toml` — thêm `androidx-compose-foundation-layout = { group = "androidx.compose.foundation", name = "foundation-layout" }`
- Modify: `core/designsystem/build.gradle.kts` — thêm `api(libs.androidx.compose.foundation.layout)`

`ScreenScaffold`/`Feedback`/`UiEffects` expose `PaddingValues`/`WindowInsets`/`Modifier.padding` trong signature công khai nhưng `foundation-layout` hiện đến chỉ qua transitive (`foundation → animation → foundation-layout`) — đúng bug class `implementation` vs `api` từng bắt nhiều lần.

**Verify:** `./gradlew :core:designsystem:compileDebugKotlin`.

---

### Task 9: NF-8 — PreferencesStore IOException khi ghi + `EventEffectLogicTest` dùng `MainDispatcherRule`

**Files:**
- Modify: `core/datastore/src/main/java/com/wavez/base/datastore/PreferencesStore.kt`
- Modify: `core/designsystem/src/test/java/com/wavez/base/designsystem/EventEffectLogicTest.kt`
- Modify: `core/designsystem/build.gradle.kts` — thêm `testImplementation(project(":core:testing"))`
- Verify: `core/ui/src/main/java/com/wavez/base/ui/BaseActivity.kt` — "no-op wrapper thừa" flagged ở review (xem dưới)

**9a. `PreferencesStore.set()/remove()`**: đường ghi chưa bắt `IOException` như đường đọc (`observe()` bắt và emit empty). Quyết định: **best-effort write** — bắt `IOException`, log qua `Logger` (`:core:datastore` đã phụ thuộc `:core:common`), không ném (nếu ném, `applyPurchases()` trong billing sẽ crash coroutine đúng lúc user vừa mua hàng). Thêm comment giải thích. Test: fake `DataStore<Preferences>` ném `IOException` từ `edit{}` → `set()`/`remove()` không ném.

**9b. `EventEffectLogicTest`**: bỏ `Dispatchers.setMain(StandardTestDispatcher(testScheduler))`/`resetMain` thủ công → dùng `@get:Rule val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher(...))` từ `:core:testing` (test phải khai báo rule với cùng `testScheduler` của `runTest`). Đảm bảo `:core:designsystem` thêm `testImplementation(project(":core:testing"))`.

**9c. "no-op wrapper thừa" trong `BaseActivity`**: xác định mục bị review flag (rà lại các method `protected open fun ... = Unit` trong `BaseActivity` so với spec v1 §6.1 và code dùng thật) — nếu thật sự không ai gọi/không mang giá trị thì xoá kèm cập nhật test/consumer; nếu là hook template cố ý (initView/initListener/initObserver) thì giữ và ghi chú lý do trong code. **Không giữ im lặng** — quyết định rõ trong PR.

**Verify:** `./gradlew :core:datastore:testDebugUnitTest :core:designsystem:testDebugUnitTest :core:ui:compileDebugKotlin`.

---

### Task 10: I11 — convention plugin Hilt/Compose + migrate module

**Files:**
- Modify: `build-logic/settings.gradle.kts` — import root version catalog:
  ```kotlin
  dependencyResolutionManagement {
      repositories { google(); mavenCentral(); gradlePluginPortal() }
      versionCatalogs {
          create("libs") { from(files("../gradle/libs.versions.toml")) }
      }
  }
  ```
- Modify: `build-logic/convention/build.gradle.kts` — thêm `implementation` cho gradle-plugin artifacts: `hilt-android-gradle-plugin` (2.60.1), `compose-compiler-gradle-plugin` (2.2.10, thuộc Kotlin), và giữ `compileOnly` AGP/Kotlin hiện có. KSP plugin classpath qua `com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.2.10-2.0.2`.
- Create: `build-logic/convention/src/main/kotlin/WzBaseAndroidHiltConventionPlugin.kt`
- Create: `build-logic/convention/src/main/kotlin/WzBaseAndroidLibraryComposeConventionPlugin.kt`
- Modify: `build-logic/convention/build.gradle.kts` — đăng ký 2 plugin id mới trong `gradlePlugin {}`.
- Migrate các module (thay 4 dòng lặp bằng 1 plugin):
  - Hilt: `:core:common`, `:core:network`, `:core:datastore`, `:core:ads`, `:core:billing`, `:app` → `id("wzbase.android.hilt")` (app vẫn giữ `android.application` + cấu hình riêng; plugin hilt chỉ thêm hilt+ksp plugin/deps).
  - Compose library: `:core:designsystem` → `id("wzbase.android.library.compose")` (bọc `wzbase.android.library` + compose plugin + `buildFeatures.compose` + BOM/ui/foundation/material3/foundation-layout deps).
  - `:app` giữ compose thủ công (có `alias(libs.plugins.kotlin.compose)` + deps riêng) — không bắt buộc đổi trong plan này.

**Chi tiết `WzBaseAndroidHiltConventionPlugin`:**
```kotlin
class WzBaseAndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.dagger.hilt.android")
            pluginManager.apply("com.google.devtools.ksp")
            dependencies {
                add("implementation", libs.findLibrary("hilt-android").get())
                add("ksp", libs.findLibrary("hilt-compiler").get())
            }
        }
    }
}
```
(`libs` accessor sinh từ version catalog import ở `build-logic/settings.gradle.kts` — nếu accessor không sinh cho tên có gạch ngang thì dùng `findLibrary("hilt-android").get()`.)

**Chi tiết `WzBaseAndroidLibraryComposeConventionPlugin`:**
```kotlin
class WzBaseAndroidLibraryComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("wzbase.android.library")
            pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
            extensions.configure<LibraryExtension> {
                buildFeatures { compose = true }
            }
            dependencies {
                add("api", libs.findLibrary("androidx-compose-bom").get())
                add("api", libs.findLibrary("androidx-compose-ui").get())
                add("api", libs.findLibrary("androidx-compose-foundation").get())
                add("api", libs.findLibrary("androidx-compose-foundation-layout").get())
                add("implementation", libs.findLibrary("androidx-compose-material3").get())
            }
        }
    }
}
```

**Verify:**
- `./gradlew build` toàn project xanh (compile + lint + unit test) — xác nhận migrate không đổi gì hành vi.
- `./gradlew :app:hiltJavaCompileDebug` xanh.

---

### Task 11: I6/I8 — Hilt test-runner base + test cho `:core:ui`/`:core:designsystem`

**11a. Hilt test-runner base (`:core:testing`):**
- Modify `core/testing/build.gradle.kts`: thêm `api(libs.hilt.android.testing)`, `api(libs.androidx.test.core.ktx)` + thêm catalog `hilt-android-testing`, `androidx-test-runner` (nếu chưa có).
- Create `core/testing/src/androidTest/java/com/wavez/base/testing/HiltTestRunner.kt`:
  ```kotlin
  class HiltTestRunner : AndroidJUnitRunner() {
      override fun newApplication(cl: ClassLoader?, className: String?, context: Context?): Application =
          super.newApplication(cl, HiltTestApplication::class.java.name, context)
  }
  ```
- Modify `app/build.gradle.kts`: `testInstrumentationRunner = "com.wavez.base.testing.HiltTestRunner"`.
- Create `app/src/androidTest/.../HiltSmokeTest.kt`: `@HiltAndroidTest` + inject một binding singleton (`EntitlementRepository` hoặc `AdGateway`) + assert non-null — chứng minh Hilt component build + inject được trong môi trường test. Xoá/cập nhật nếu cần `@UninstallModules` (chưa cần — smoke test chỉ inject binding thật).
- 2 androidTest showcase hiện có: giữ nguyên (chúng không dùng Hilt injection tường minh nên chạy được dưới HiltTestRunner).

**11b. Test `:core:ui`:**
- Modify `core/ui/build.gradle.kts`: thêm `testImplementation(libs.junit)`, `testImplementation(libs.kotlinx.coroutines.test)`, `testImplementation(project(":core:testing"))`.
- Tạo test cho logic test được JVM-thuần (không cần instrumentation):
  - `ConnectivityDelegate`: dùng fake `ConnectivityMonitor` (tạo `FakeConnectivityMonitor` local hoặc trong `:core:testing`) + `MainDispatcherRule` — assert `onLost`/`onRestored` callback đúng theo `isConnected`.
  - `BindingListAdapter`: dùng 1 `DiffUtil.ItemCallback` đơn giản + `submitList` — assert DiffUtil sinh `notifyItem*` đúng (qua `ListUpdateCallback` fake). (ViewBinding item binding cần View — giới hạn test ở DiffUtil logic bằng cách test qua `ListAdapter` với item render bỏ qua hoặc tách DiffUtil ra helper.)

**11c. Test `:core:designsystem`:**
- Đã có `EventEffectLogicTest` (task 9b dọn).
- Bổ sung test logic thuần nếu còn (vd bất kỳ mapping/state nào tách được khỏi composable). Không bắt buộc thêm compose-ui-test infra trong Phase 0 (composable UI test là follow-up riêng — ghi chú).

**Verify:**
- `./gradlew :core:ui:testDebugUnitTest :core:testing:testDebugUnitTest`.
- `./gradlew :app:assembleDebugAndroidTest` (hoặc connected test nếu có device).

---

### Task 12: Full project verification + review toàn nhánh

- `./gradlew build` (compile + lint + unit test toàn bộ module) xanh.
- `./gradlew :app:hiltJavaCompileDebug` xanh — xác nhận `AdGateway`/`PremiumGate` resolve đúng, không `[Dagger/DuplicateBindings]`/`[Dagger/DependencyCycle]`.
- Review toàn nhánh (`superpowers:requesting-code-review`) trước khi merge vào `master`, đúng quy trình 2 plan trước — đặc biệt soát: `implementation` vs `api` (AdGateway deps), không đổi hành vi sản phẩm ngoài phạm vi, TDD có thiếu sót không, quyết định NF-8 (9c) được nêu rõ.
- Sau khi merge: cập nhật `docs/PROJECT_STATUS.md` (đánh dấu Phase 0 xong, dời qua Phase 1) và `docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md` (đánh dấu I3/I4/I6/I8/I11/NF-5/6/7/8 đã xong, còn lại chỉ Minor đã note).

## Xác minh tổng thể

- `AdGateway` seam đầy đủ 5 format, `AdFlowGateway` pass-through, `FakeAdGateway` dùng chung ở `:core:testing` — không code nào gọi `AdFlow` trực tiếp ngoài `AdFlowGateway` và `WzBaseApplication` (chỗ `AdFlow.initialize{}` vốn cố ý).
- `AdGatedNavigator` giữ nguyên hành vi + crash-guard, test phủ bằng `FakeAdGateway`.
- `ViewShowcaseActivity` và `ComposeShowcaseActivity` nhất quán về DI (cùng `@AndroidEntryPoint` + inject `Navigator` + `by viewModels()`).
- Convention plugin `wzbase.android.hilt`/`wzbase.android.library.compose` hoạt động, đã migrate, build xanh.
- `:core:testing` có `FakeAdGateway` + Hilt test-runner base; `:core:ui`/`:core:designsystem` có test nơi logic test được JVM-thuần.
- NF-5/6/7/8 xử lý đúng vấn đề được flag, có test/phủ nơi khả thi.

## Known limitation / lưu ý

- `AdFlowGateway` (pass-through) không có unit test riêng — chấp nhận (trivial), verify qua `:app` build + Hilt smoke test (task 11a).
- `BaseActivity`/`BaseFragment` inset (NF-6) không có unit test JVM-thuần — cần xác nhận bằng tay trên thiết bị RTL khi có cơ hội.
- Compose UI test (instrumented, `createAndroidComposeRule`) cho `:core:designsystem` không nằm trong Phase 0 — để cho plan riêng khi có nhu cầu thật.
- `billing_library` known limitation (BillingResult) — nằm Phase 4, không đụng ở đây.
