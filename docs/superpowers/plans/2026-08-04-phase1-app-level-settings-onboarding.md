# Kế hoạch: Phase 1 — App-level: Settings, Onboarding, Locale, Rate/Share/Feedback

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

## Context

Phase 0 (nền tảng) đã xong và merge. Phase 1 theo spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md`) §6 (Settings), §7 (Onboarding), §6.3 (LocaleDelegate), §11 (Rate/Share/Feedback) — biến `:app` từ "chỉ showcase" thành **base app chạy được ngay** với màn hình Home/Settings/Onboarding thật.

Nguyên tắc **default-first** (spec §1): mọi thứ có default hoạt động được — dark mode mặc định theo hệ thống, locale mặc định theo hệ thống, onboarding chỉ xuất hiện lần đầu.

## Global Constraints

- `:core:ui`/`:core:designsystem` không phụ thuộc `:core:ads`/`:core:billing`/`:core:network` — `LocaleDelegate` ở `:core:ui` chỉ dùng `LocaleProvider` (ở `:core:common`), không đụng SettingsRepository.
- Màn hình Compose dùng `:core:designsystem` (`AppTheme`, `ScreenScaffold`, `EventEffect`, `collectAsUiState`).
- Navigate qua `Navigator`/`NavTarget` (`:core:common`) — ViewModel phát `UiEvent` điều hướng, Activity collect và gọi `navigator.navigate` (pattern showcase hiện có).
- Hilt: binding app-level ở `:app`'s `di/`; repository inject `PreferencesStore` + `@ApplicationScope CoroutineScope`.
- TDD: test JVM-thuần (`SettingsRepository`, ViewModel qua fake + Turbine), không cần instrumentation.

## Not covered by this plan (để plan sau)

- Phase 2: `feature/paywall` + Restore UI.
- Phase 3: `:core:remote-config`, `:core:analytics`, `:core:update`.
- Phase 4: `:ads-compose`, fix `billing_library` upstream.
- Dark mode cho màn hình View/XML (chỉ Compose trong Phase 1 — ghi chú trong code).
- Navigation-Compose (giữ pattern multi-Activity + Intent hiện tại).
- Cập nhật string đa ngôn ngữ thật / danh sách locale đầy đủ — chỉ sample `vi`/`en`.

---

### Task 1: `SettingsRepository` + `ThemeMode` (TDD)

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/ThemeMode.kt`
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/SettingsRepository.kt` (interface + `DefaultSettingsRepository`)
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/di/SettingsModule.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/feature/settings/SettingsRepositoryTest.kt`

```kotlin
// ThemeMode.kt
enum class ThemeMode { System, Light, Dark }

fun ThemeMode.resolve(isSystemDark: Boolean): Boolean = when (this) {
    ThemeMode.System -> isSystemDark
    ThemeMode.Light -> false
    ThemeMode.Dark -> true
}
```

```kotlin
// SettingsRepository.kt
interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val localeTag: StateFlow<String?>
    val onboardingSeen: StateFlow<Boolean>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLocale(tag: String?)
    suspend fun setOnboardingSeen()
}

class DefaultSettingsRepository @Inject constructor(
    private val preferencesStore: PreferencesStore,
    @ApplicationScope private val scope: CoroutineScope,
) : SettingsRepository {
    override val themeMode: StateFlow<ThemeMode> = preferencesStore
        .observe(THEME_MODE_KEY, ThemeMode.System.name)
        .map { runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.System) }
        .stateIn(scope, SharingStarted.Eagerly, ThemeMode.System)

    override val localeTag: StateFlow<String?> = preferencesStore
        .observe(LOCALE_TAG_KEY, null)
        .stateIn(scope, SharingStarted.Eagerly, null)

    override val onboardingSeen: StateFlow<Boolean> = preferencesStore
        .observe(ONBOARDING_SEEN_KEY, false)
        .stateIn(scope, SharingStarted.Eagerly, false)

    override suspend fun setThemeMode(mode: ThemeMode) = preferencesStore.set(THEME_MODE_KEY, mode.name)
    override suspend fun setLocale(tag: String?) = preferencesStore.set(LOCALE_TAG_KEY, tag)
    override suspend fun setOnboardingSeen() = preferencesStore.set(ONBOARDING_SEEN_KEY, true)

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("settings_theme_mode")
        val LOCALE_TAG_KEY = stringPreferencesKey("settings_locale_tag")
        val ONBOARDING_SEEN_KEY = stringPreferencesKey("settings_onboarding_seen")
    }
}
```

Key dùng kiểu `String?` cho `localeTag` — `PreferencesStore.observe(key, null)` trả `Flow<String?>`, `set` lưu nullable (datastore preferences hỗ trợ null = xoá key).

**DI (`feature/settings/di/SettingsModule.kt`):** `@Binds @Singleton DefaultSettingsRepository → SettingsRepository`.

**Test:** dùng `PreferenceDataStoreFactory` + temp file (pattern `PreferencesStoreTest`) + `MainDispatcherRule`:
1. Defaults: `themeMode == System`, `localeTag == null`, `onboardingSeen == false`.
2. `setThemeMode(Dark)` → flow emit `Dark`.
3. `setLocale("vi")` → emit `"vi"`; `setLocale(null)` → emit `null`.
4. `setOnboardingSeen()` → emit `true`.
5. `ThemeMode.resolve`: System→isSystemDark, Light→false, Dark→true.

**Verify:** `./gradlew :app:testDebugUnitTest`.

---

### Task 2: Locale — `LocaleResolver` + `LocaleProvider` binding + `LocaleDelegate` + `LocaleAwareComponentActivity`

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/di/LocaleProviderModule.kt` — `@Provides @Singleton fun provideLocaleProvider(settingsRepository): LocaleProvider = { LocaleResolver.resolve(settingsRepository.localeTag.value) }`
- Create: `app/src/main/java/com/wavez/wzandroidbase/util/LocaleResolver.kt` (pure, testable)
- Create: `core/ui/src/main/java/com/wavez/base/ui/LocaleDelegate.kt`
- Create: `app/src/main/java/com/wavez/wzandroidbase/ui/LocaleAwareComponentActivity.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/util/LocaleResolverTest.kt`

```kotlin
// LocaleResolver.kt (app)
object LocaleResolver {
    fun resolve(tag: String?, fallback: Locale = Locale.getDefault()): Locale =
        tag?.takeIf { it.isNotBlank() }?.let { Locale.forLanguageTag(it) } ?: fallback
}
```

```kotlin
// LocaleDelegate.kt (core:ui)
class LocaleDelegate(private val localeProvider: LocaleProvider) {
    fun attachBaseContext(base: Context): Context {
        val locale = localeProvider.currentLocale()
        val config = Configuration(base.resources.configuration).apply { setLocale(locale) }
        return base.createConfigurationContext(config)
    }
}
```

```kotlin
// LocaleAwareComponentActivity.kt (app) — base cho màn hình Compose mới
abstract class LocaleAwareComponentActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        // Hilt field injection chưa sẵn sàng ở đây -> lấy LocaleProvider qua @EntryPoint (spec §6.3)
        val provider = EntryPointAccessors.fromApplication(
            newBase.applicationContext, LocaleProviderEntryPoint::class.java,
        ).localeProvider()
        super.attachBaseContext(LocaleDelegate(provider).attachBaseContext(newBase))
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface LocaleProviderEntryPoint {
    fun localeProvider(): LocaleProvider
}
```

`LocaleProvider` binding dùng snapshot `localeTag.value` (đồng bộ, không suspend) — đúng shape `fun interface LocaleProvider { fun currentLocale(): Locale }` có sẵn ở `:core:common`. Đổi locale trong Settings → `setLocale` → Activity `recreate()` để áp lại.

**Test:** `LocaleResolverTest` — `null`/blank → fallback; `"vi"` → `Locale("vi")`; tag không hợp lệ → fallback (hoặc `forLanguageTag` behaviour — assert theo thực tế). `LocaleDelegate.attachBaseContext` phụ thuộc Context thật — không unit-test JVM (ghi chú).

**Verify:** `./gradlew :core:ui:compileDebugKotlin :app:testDebugUnitTest`.

---

### Task 3: Rate/Share/Feedback utils + `AppLinks` config

**Files:**
- Modify: `app/src/main/java/com/wavez/wzandroidbase/di/CoreConfigurationModule.kt` — thêm `AppLinks` (storeUrl, feedbackEmail) với placeholder default
- Create: `app/src/main/java/com/wavez/wzandroidbase/util/RateShareFeedback.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/util/RateShareFeedbackTest.kt`

```kotlin
data class AppLinks(val playStoreUrl: String, val feedbackEmail: String)

object RateShareFeedback {
    fun rateIntent(context: Context, url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url))

    fun shareTextIntent(context: Context, message: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }.let { Intent.createChooser(it, null) }

    fun feedbackIntent(context: Context, email: String): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
}
```

Config placeholder trong `CoreConfigurationModule`: `AppLinks("https://play.google.com/store/apps/details?id=com.wavez.wzandroidbase", "feedback@wavez.base")` — app thật tự thay (đúng convention placeholder như `NetworkConfig.baseUrl`).

**Test:** `rateIntent` action/URI đúng; `feedbackIntent` `mailto` đúng; `shareTextIntent` có `EXTRA_TEXT`. (Cần `Context` cho `createChooser`? `Intent.createChooser` không cần context — OK JVM thuần với `unitTests.isReturnDefaultValues`.)

**Verify:** `./gradlew :app:testDebugUnitTest`.

---

### Task 4: `feature/settings` — `SettingsViewModel` + `SettingsActivity` (Compose)

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/SettingsViewModel.kt`
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/ui/SettingsActivity.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/feature/settings/SettingsViewModelTest.kt`

`SettingsViewModel` (Hilt, `@Inject constructor(settingsRepository, applicationScope)`):
- Expose `themeMode`, `localeTag` từ repository.
- `fun selectThemeMode(mode)` → `viewModelScope.launch { repo.setThemeMode(mode) }`
- `fun selectLocale(tag: String?)` → `viewModelScope.launch { repo.setLocale(tag) }`
- `fun openRate()` → `sendEvent(RateAppEvent)`; `openShare()` → `sendEvent(ShareAppEvent)`; `openFeedback()` → `sendEvent(FeedbackAppEvent)` (Activity xử lý intent vì cần Context).

`SettingsActivity : LocaleAwareComponentActivity`:
- `@AndroidEntryPoint`, inject `Navigator`.
- `setContent { AppTheme(darkTheme = themeMode.resolve(isSystemDark)) { ScreenScaffold { ... } } }`.
- Đọc `themeMode` + `localeTag` qua `collectAsUiState()`.
- UI: tiêu đề; 3 lựa chọn theme (radio/segmented: System/Light/Dark); locale picker (System/vi/en) — mỗi lựa chọn đổi locale thì `recreate()` sau `setLocale`; nút "Đánh giá", "Chia sẻ", "Phản hồi" → `EventEffect` bắt `RateAppEvent`/... và launch intent.
- Nút back → `navigator.back()` (hoặc system back default).

**Test (`SettingsViewModelTest`):** fake `SettingsRepository` (implement interface, `MutableStateFlow` như `FakeEntitlementRepository` style — tạo local fake) + `MainDispatcherRule` + Turbine:
1. `selectThemeMode(Dark)` → repository nhận `Dark`.
2. `openRate()` → emit `RateAppEvent`.
3. `openFeedback()` → emit `FeedbackAppEvent`.

**Verify:** `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

---

### Task 5: `feature/onboarding` — `OnboardingViewModel` + `OnboardingActivity` (Compose)

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/onboarding/OnboardingViewModel.kt`
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/onboarding/ui/OnboardingActivity.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/feature/onboarding/OnboardingViewModelTest.kt`

`OnboardingViewModel(repository)`:
- `fun finish()` → `viewModelScope.launch { repo.setOnboardingSeen() }; sendEvent(OnboardingDoneEvent)` (Activity `finish()` để về Home).
- `fun skip()` → `sendEvent(OnboardingDoneEvent)` — không set flag (lần sau vẫn có onboarding nếu dùng nút "Xem lại").

`OnboardingActivity : LocaleAwareComponentActivity`, Compose 1 trang mẫu: tiêu đề + mô tả + nút "Bắt đầu" (`finish()`) + nút "Bỏ qua" (`skip()`). `EventEffect` bắt `OnboardingDoneEvent` → `finish()`.

**Test:** `finish()` set `onboardingSeen` (qua fake repo) + emit `OnboardingDoneEvent`; `skip()` emit event không set flag.

**Verify:** `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

---

### Task 6: `feature/home` — `HomeViewModel` + `HomeActivity` (Compose) + first-launch routing

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/home/HomeViewModel.kt`
- Create: `app/src/main/java/com/wavez/wzandroidbase/feature/home/ui/HomeActivity.kt`
- Create: `app/src/test/java/com/wavez/wzandroidbase/feature/home/HomeViewModelTest.kt`

`HomeViewModel(repository)`:
- `val state` — hiển thị title/description.
- `init`: `viewModelScope.launch { if (!repo.onboardingSeen.first()) sendEvent(NavigateHomeEvent(AppTarget.Onboarding)) }`.
- `fun openSettings()` / `openOnboarding()` / `openViewShowcase()` / `openComposeShowcase()` → emit `NavigateHomeEvent(target)`.

`HomeActivity : LocaleAwareComponentActivity`, Compose: tiêu đề "WzAndroidBase", mô tả; danh sách nút: Settings, Onboarding (xem lại), View showcase, Compose showcase. `EventEffect` → `navigator.navigate(target)`.

**Test:** 
1. `onboardingSeen == false` tại init → emit `NavigateHomeEvent(Onboarding)`.
2. `onboardingSeen == true` → không emit event điều hướng.
3. `openSettings()` → emit `NavigateHomeEvent(Settings)`.

**Verify:** `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

---

### Task 7: Consolidate navigation — `AppTarget` + `AppNavigator` + `AppNavigationModule` + manifest

**Files:**
- Create: `app/src/main/java/com/wavez/wzandroidbase/navigation/AppTarget.kt`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/showcase/` — thay `ShowcaseTarget` bằng `AppTarget` (ShowcaseViewModel, View/ComposeShowcaseActivity, ShowcaseViewModelTest)
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/showcase/IntentShowcaseNavigator.kt` → `app/src/main/java/com/wavez/wzandroidbase/navigation/AppNavigator.kt`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/di/ShowcaseModule.kt` → `app/src/main/java/com/wavez/wzandroidbase/di/AppNavigationModule.kt`
- Modify: `app/src/main/AndroidManifest.xml` — `HomeActivity` làm launcher, thêm `SettingsActivity`/`OnboardingActivity`

```kotlin
// navigation/AppTarget.kt
enum class AppTarget : NavTarget { Home, Settings, Onboarding, ViewShowcase, ComposeShowcase }
```

`AppNavigator` (Intent, `@ActivityContext`): map đủ 5 target → `HomeActivity`/`SettingsActivity`/`OnboardingActivity`/`ViewShowcaseActivity`/`ComposeShowcaseActivity`; `back()` = `(context as? Activity)?.finish()`.

`AppNavigationModule` (ActivityComponent): `provideNavigator(plainNavigator: AppNavigator, adGateway, @ActivityContext) = AdGatedNavigator(delegate = plainNavigator, adGateway, activity, placementId = "app_navigation_interstitial")`. (Dùng tên placement mới — `WzBaseApplication` đăng ký thêm? Giữ placement `showcase_navigation_interstitial` hiện có để không phải sửa `AdFlow.initialize` — crash-guard xử lý placement chưa đăng ký.)

Manifest: launcher chuyển sang `HomeActivity`; `ViewShowcaseActivity` đổi `exported=false`; thêm `SettingsActivity`/`OnboardingActivity`.

**Verify:** `./gradlew :app:assembleDebug` xanh; `:app:hiltJavaCompileDebug` xanh (không duplicate binding).

---

### Task 8: Full verification + review toàn nhánh + docs

- `./gradlew build` xanh (compile + lint + unit test).
- `:app:assembleDebugAndroidTest` xanh (androidTest hiện có vẫn chạy).
- Review toàn nhánh (`superpowers:requesting-code-review`) trước khi merge — soát: dark mode resolve đúng, locale áp đúng, không đổi hành vi showcase, `implementation` vs `api`.
- Sau khi merge: cập nhật `docs/PROJECT_STATUS.md` (Phase 1 xong) + plan doc đánh dấu done.

## Xác minh tổng thể

- `SettingsRepository` lưu/dọc đúng qua DataStore, `ThemeMode.resolve` đúng.
- Dark mode: màn hình Compose mới đổi theme theo `themeMode` (default System).
- Locale: đổi `vi`/`en` → context được wrap đúng, Activity recreate.
- Onboarding: lần chạy đầu từ Home tự chuyển sang Onboarding; "Bắt đầu" set flag + về Home; lần sau không chuyển nữa.
- Rate/Share/Feedback mở đúng intent.
- Home là launcher mới, showcase vẫn truy cập được.
