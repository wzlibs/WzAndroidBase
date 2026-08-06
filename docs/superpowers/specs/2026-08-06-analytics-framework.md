# Analytics Framework — screen tracking, Firebase + BigQuery

## Context

`WzAndroidBase` already has a minimal analytics seam: `AnalyticsTracker` interface,
`NoOpAnalyticsTracker`, and `AnalyticsOptionalModule` (`@BindsOptionalOf`) in
`com.wz.base.core.analytics`. The seam exists but has no real implementation and no
screen-tracking strategy.

The goal is to promote this seam into a production-ready **screen-tracking** framework. Only
user-flow (screen navigation) is tracked — there is no action/event logging.

The project is a **single-module** app (`:app`). All source lives under
`app/src/main/java/com/wz/base/`. Firebase BoM `34.17.0` is already configured via
`platform(libs.firebase.bom)`.

## Goal

1. Add `firebase-analytics` dependency (no `-ktx` suffix; not needed from BoM v34+).
2. Implement screen tracking in `com.wz.base.core.analytics`.
3. Replace the optional Hilt binding with a required `FirebaseAnalyticsTracker` binding.
4. Introduce navigation-based screen tracking — features call it explicitly, never via `onResume`.
5. Document BigQuery export readiness.
6. All existing app behaviour unchanged; only `screen_view` events are added.

## Scope / non-goals

**In scope**

- `FirebaseAnalyticsTracker` (production) + updated `NoOpAnalyticsTracker`.
- `AnalyticsScreen` interface + `AnalyticsNavigationLogger`.
- `AppNavigator` helper replacing direct `startActivity` calls in feature screens.
- Hilt module binding `FirebaseAnalyticsTracker` as `AnalyticsTracker`.
- Unit tests.
- BigQuery readiness doc (inline in this spec, confirmed during implementation).

**Out of scope**

- Action/event logging (button clicks, settings rows, onboarding steps, consent, ads, rate/update
  prompts, external links). Only `screen_view` user-flow tracking is emitted.
- Crashlytics, FCM, Performance Monitoring.
- Realtime / streaming export to BigQuery.
- Multi-module refactor.
- Any server-side / backend implementation.

## Dependencies

`gradle/libs.versions.toml` — add library alias (no version needed; controlled by BoM):

```toml
firebase-analytics = { group = "com.google.firebase", name = "firebase-analytics" }
```

`app/build.gradle.kts` — add inside `dependencies { }`:

```kotlin
implementation(libs.firebase.analytics)
```

Do **not** add `firebase-analytics-ktx` — the KTX artifact is not published separately in BoM v34+.

## Architecture

```
AnalyticsTracker (interface)
  ├── NoOpAnalyticsTracker          (test / standalone)
  └── FirebaseAnalyticsTracker      (runtime, @Singleton via Hilt)

AnalyticsScreen (interface)          ← features implement / declare
AnalyticsNavigationLogger            ← called by AppNavigator on success

AppNavigator                         ← replaces raw startActivity in features
  └── calls AnalyticsNavigationLogger.onNavigated(screen)
         └── calls analyticsTracker.logScreenView(screen.analyticsScreenName)
```

Event flow for a screen change:

```
Feature calls AppNavigator.navigate(context, screen, intent)
  → startActivity(intent)
  → AnalyticsNavigationLogger.onNavigated(screen)
      → analyticsTracker.logScreenView(screen.analyticsScreenName)
```

## Components

### 1. `AnalyticsTracker` (updated interface)

File: `core/analytics/AnalyticsTracker.kt`

```kotlin
interface AnalyticsTracker {
    fun setUserId(userId: String?)

    fun logScreenView(screenName: String)
}
```

`logScreenView(screenName: String)` contract: callers **must** pass a non-blank name.
Implementations may `require(screenName.isNotBlank())` to fail fast.

### 2. `NoOpAnalyticsTracker` (updated)

Keep all methods callable and doing nothing. Used in unit tests and standalone builds.

### 3. `FirebaseAnalyticsTracker`

File: `core/analytics/FirebaseAnalyticsTracker.kt`  
Annotation: `@Singleton`

- The `FirebaseAnalytics` instance is provided by `AnalyticsModule` via
  `FirebaseAnalytics.getInstance(context)` (keeps the tracker constructor injectable/testable).
- `logScreenView(screenName)`:
  - `require(screenName.isNotBlank())`
  - Calls `firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, toBundle(mapOf(…)))`
    with at minimum:
    - `FirebaseAnalytics.Param.SCREEN_NAME → screenName`
    - `FirebaseAnalytics.Param.SCREEN_CLASS → screenName`
  - Does **not** call the deprecated `setCurrentScreen`.
- `setUserId(userId)` calls `firebaseAnalytics.setUserId(userId)`.

**Bundle mapper rules** (implement as an `internal fun toBundle(params: Map<String, Any?>): Bundle`):

| Kotlin type | Bundle put method |
|---|---|
| `String` | `putString` |
| `Int` | `putLong` (widened) |
| `Long` | `putLong` |
| `Float` | `putDouble` (widened) |
| `Double` | `putDouble` |
| `Boolean` | `putLong(if value 1L else 0L)` |
| `null` | skip |
| anything else | skip, no throw |

### 4. `AnalyticsModule`

File: `core/analytics/di/AnalyticsModule.kt`

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @Binds @Singleton
    abstract fun bindAnalyticsTracker(impl: FirebaseAnalyticsTracker): AnalyticsTracker

    companion object {
        @Provides @Singleton
        fun provideFirebaseAnalytics(@ApplicationContext context: Context): FirebaseAnalytics =
            FirebaseAnalytics.getInstance(context)
    }
}
```

**Remove** `AnalyticsOptionalModule` (`@BindsOptionalOf`): having both an optional binding and a
required binding for the same type causes a Hilt compile-time conflict. Once Firebase is the real
provider, the optional indirection is unnecessary.

### 5. `AnalyticsScreen`

File: `core/analytics/screen/AnalyticsScreen.kt`

```kotlin
interface AnalyticsScreen {
    val analyticsScreenName: String
}
```

Any screen (Activity, destination data class, etc.) that wants analytics tracking implements this.
`analyticsScreenName` must be a hardcoded `const` or stable string — never derived from a class name.

### 6. `AnalyticsNavigationLogger`

File: `core/analytics/screen/AnalyticsNavigationLogger.kt`

```kotlin
class AnalyticsNavigationLogger @Inject constructor(
    private val analyticsTracker: AnalyticsTracker,
) {
    private var lastLoggedScreen: String? = null

    fun onNavigated(screen: AnalyticsScreen) {
        val name = screen.analyticsScreenName
        if (name == lastLoggedScreen) return   // dedup on same screen
        lastLoggedScreen = name
        analyticsTracker.logScreenView(name)
    }
}
```

Only logs when the navigation layer confirms a new destination. Does **not** use lifecycle callbacks.

### 7. `AppNavigator`

File: `core/analytics/AppNavigator.kt`

```kotlin
class AppNavigator @Inject constructor(
    private val navigationLogger: AnalyticsNavigationLogger,
) {
    fun navigate(context: Context, screen: AnalyticsScreen, intent: Intent) {
        context.startActivity(intent)
        navigationLogger.onNavigated(screen)
    }
}
```

Features use `BaseActivity` navigation helpers — `navigate(screen, intent)` (plain) and
`navigateWithAd(screen, intent, placementId)` (ad-gated) — instead of calling `startActivity`
directly. Both require an `AnalyticsScreen` and **always** log the destination via `AppNavigator`,
so a non-ad navigation never misses the screen-view. `startActivity` is reserved for external links
(e.g. `SettingsActivity.openUrl`), which are not app screens and emit no `screen_view`. Ad-gated
navigation keeps showing the interstitial and only navigates/logs after the ad is dismissed.

### 8. Screen declarations (per feature)

Each feature Activity (or a companion object) declares its `AnalyticsScreen`:

```kotlin
// in SplashActivity.kt
companion object : AnalyticsScreen {
    override val analyticsScreenName = "splash"
}
```

Stable names (hardcoded, not generated):

| Feature | `analyticsScreenName` |
|---|---|
| Splash | `"splash"` |
| Language selection | `"language_selection"` |
| Onboarding | `"onboarding"` |
| Home | `"home"` |
| Settings | `"settings"` |

The initial screen (splash) is not emitted as a `screen_view` — nothing navigates to it; only
navigation destinations are tracked.

## BigQuery readiness

Firebase Analytics → BigQuery link is enabled in **Firebase Console → Project settings →
Integrations → BigQuery → Link**.

Once linked:

- Dataset: `analytics_<property_id>` in the linked GCP project.
- Table: `events_YYYYMMDD` (daily) + `events_intraday_YYYYMMDD` (streaming, if enabled).
- `screen_view` maps to the `screen_name` / `screen_class` event params.
- First export can take up to 48 hours after linking.

Backend / dashboard queries rely on the stable `analyticsScreenName` values.
**Never rename** them after production rollout — doing so breaks historical queries.

PII rules: do not log email, phone number, raw auth tokens, advertising IDs, or URLs containing
sensitive query parameters.

## Error handling

- `FirebaseAnalytics.logEvent` is fire-and-forget; failures are silently swallowed by the SDK.
- `logScreenView` with blank name throws `IllegalArgumentException` via `require` — treated as a
  programming error caught at test/debug time.
- Bundle mapper silently drops unsupported types and nulls; events are never suppressed due to a
  bad param value.

## Testing

File: `app/src/test/java/com/wz/base/core/analytics/`

| Test class | What it covers |
|---|---|
| `NoOpAnalyticsTrackerTest` | all methods callable without exception |
| `BundleMapperTest` | String/Int/Long/Float/Double/Boolean/null/unknown types; Boolean→Long |
| `FirebaseAnalyticsTrackerTest` | `logScreenView` creates correct bundle; blank name throws; `setUserId` delegates |
| `AnalyticsNavigationLoggerTest` | logs on first call; deduplicates same screen; logs again on new screen |

Do **not** test real Firebase network calls or Firebase SDK internals.

Use Robolectric (`@RunWith(RobolectricTestRunner::class)`) for classes that require `Context` or
`Bundle` (Android framework classes not available in plain JVM tests).

## Verification

Run after implementation:

```bash
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew ktlintCheck detekt
ANDROID_HOME=/home/nam/Android/Sdk ./gradlew :app:assembleDebug --stacktrace
```

Static checks (expected: no matches for the first three):

```bash
rg 'firebase-analytics-ktx' .
rg 'setCurrentScreen' app/src/main/java app/src/test/java
rg 'onResume\(|onStart\(' app/src/main/java/com/wz/base/core/analytics
rg 'simpleName|javaClass|::class\.java\.name' app/src/main/java/com/wz/base/core/analytics
rg 'FirebaseAnalyticsTracker|AnalyticsNavigationLogger|logScreenView' \
    app/src/main/java app/src/test/java
```

## Acceptance criteria

- [ ] App builds with `firebase-analytics` dependency; `firebase-analytics-ktx` is absent.
- [ ] Hilt provides exactly one `AnalyticsTracker` binding at runtime (`FirebaseAnalyticsTracker`).
- [ ] `AnalyticsOptionalModule` (`@BindsOptionalOf`) is removed; no compile conflict.
- [ ] `AnalyticsTracker` has no dependency on Activity, Fragment, or any screen class.
- [ ] `core/analytics` contains no hardcoded screen names (splash/home/onboarding/settings).
- [ ] No class-name-to-screen-name inference exists anywhere.
- [ ] No `screen_view` is logged from `onResume`, `onStart`, or any lifecycle callback.
- [ ] Every `screen_view` originates from `AppNavigator → AnalyticsNavigationLogger`.
- [ ] All app-screen navigation goes through `BaseActivity.navigate` / `navigateWithAd`
      (both log); `startActivity` is used only for external links, never for app screens.
- [ ] All feature screens implement `AnalyticsScreen` with a hardcoded `analyticsScreenName`.
- [ ] Missing `analyticsScreenName` is a compile-time error (interface not implemented).
- [ ] No action/event logging exists outside `screen_view` (user-flow only).
- [ ] No PII is logged in any analytics call.
- [ ] All unit tests pass (`testDebugUnitTest`).
- [ ] `lintDebug`, `ktlintCheck`, `detekt` pass without new errors.
