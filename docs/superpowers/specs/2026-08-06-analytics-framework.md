# Analytics Framework — screen tracking, action logging, Firebase + BigQuery

## Context

`WzAndroidBase` already has a minimal analytics seam: `AnalyticsTracker` interface,
`NoOpAnalyticsTracker`, and `AnalyticsOptionalModule` (`@BindsOptionalOf`) in
`com.wz.base.core.analytics`. The seam exists but has no real implementation, no event/param
constants, and no screen-tracking strategy.

The goal is to promote this seam into a production-ready Analytics Framework:

- Centralised event + param constants (stable names for BigQuery queries).
- `FirebaseAnalyticsTracker` bound as the real `AnalyticsTracker` at runtime.
- Explicit, navigation-driven screen tracking — no class-name inference, no lifecycle callbacks.
- Unit tests that document every non-trivial behaviour.

The project is a **single-module** app (`:app`). All source lives under
`app/src/main/java/com/wz/base/`. Firebase BoM `34.17.0` is already configured via
`platform(libs.firebase.bom)`.

## Goal

1. Add `firebase-analytics` dependency (no `-ktx` suffix; not needed from BoM v34+).
2. Implement the full analytics API in `com.wz.base.core.analytics`.
3. Replace the optional Hilt binding with a required `FirebaseAnalyticsTracker` binding.
4. Introduce navigation-based screen tracking — features call it explicitly, never via `onResume`.
5. Document BigQuery export readiness.
6. All existing app behaviour unchanged; only analytics events are added.

## Scope / non-goals

**In scope**

- `AnalyticsEvent` data class, `AnalyticsParam` object, `AnalyticsEventNames` object.
- `FirebaseAnalyticsTracker` (production) + updated `NoOpAnalyticsTracker`.
- `AnalyticsScreen` interface + `AnalyticsNavigationLogger`.
- `AppNavigator` helper replacing direct `startActivity` calls in feature screens.
- Hilt module binding `FirebaseAnalyticsTracker` as `AnalyticsTracker`.
- Action logging in each base feature (splash, language, onboarding, home, settings).
- Unit tests.
- BigQuery readiness doc (inline in this spec, confirmed during implementation).

**Out of scope**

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

### 1. `AnalyticsEvent`

File: `core/analytics/AnalyticsEvent.kt`

```kotlin
data class AnalyticsEvent(
    val name: String,
    val params: Map<String, Any?> = emptyMap(),
)
```

Immutable; represents a single analytics event before it is dispatched.

### 2. `AnalyticsParam`

File: `core/analytics/AnalyticsParam.kt`

`object` with `const val` in `snake_case`. These names **must never be renamed** — they appear in
BigQuery column names.

```
screen_name, screen_class, action, source, target, result, item_id, item_name,
value, error_code, duration_ms, placement_id, page_index, language_code,
theme_mode, locale_tag
```

### 3. `AnalyticsEventNames`

File: `core/analytics/AnalyticsEventNames.kt`

`object` with `const val` in `snake_case`. Same stability guarantee as `AnalyticsParam`.

```
screen_view, button_click, navigation, settings_row_click, settings_change,
onboarding_page_view, onboarding_next, onboarding_skip, onboarding_complete,
language_selected, update_check, rate_prompt, external_link_open,
ad_requested, ad_closed, consent_resolved
```

### 4. `AnalyticsTracker` (updated interface)

File: `core/analytics/AnalyticsTracker.kt`

Keep existing methods; add overload:

```kotlin
fun logEvent(event: AnalyticsEvent)
```

Default implementation delegates to `logEvent(event.name, event.params)`.

`logScreenView(screenName: String)` contract: callers **must** pass a non-blank name.
Implementations may `require(screenName.isNotBlank())` to fail fast.

### 5. `NoOpAnalyticsTracker` (updated)

Keep all methods callable and doing nothing. Implement the new `logEvent(AnalyticsEvent)` overload
(no-op as well). Used in unit tests and standalone builds.

### 6. `FirebaseAnalyticsTracker`

File: `core/analytics/FirebaseAnalyticsTracker.kt`  
Annotation: `@Singleton`

```kotlin
class FirebaseAnalyticsTracker @Inject constructor(
    @ApplicationContext private val context: Context,
) : AnalyticsTracker { … }
```

- Obtains instance via `FirebaseAnalytics.getInstance(context)`.
- `logEvent(name, params)` converts `params` to a `Bundle` via an `internal` mapper function, then
  calls `firebaseAnalytics.logEvent(name, bundle)`.
- `logEvent(event: AnalyticsEvent)` delegates to `logEvent(event.name, event.params)`.
- `logScreenView(screenName)`:
  - `require(screenName.isNotBlank())`
  - Calls `logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, mapOf(…))` with at minimum:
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

### 7. `AnalyticsModule`

File: `core/analytics/di/AnalyticsModule.kt`

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {
    @Binds @Singleton
    abstract fun bindAnalyticsTracker(impl: FirebaseAnalyticsTracker): AnalyticsTracker
}
```

**Remove** `AnalyticsOptionalModule` (`@BindsOptionalOf`): having both an optional binding and a
required binding for the same type causes a Hilt compile-time conflict. Once Firebase is the real
provider, the optional indirection is unnecessary.

### 8. `AnalyticsScreen`

File: `core/analytics/screen/AnalyticsScreen.kt`

```kotlin
interface AnalyticsScreen {
    val analyticsScreenName: String
}
```

Any screen (Activity, destination data class, etc.) that wants analytics tracking implements this.
`analyticsScreenName` must be a hardcoded `const` or stable string — never derived from a class name.

### 9. `AnalyticsNavigationLogger`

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

### 10. `AppNavigator`

File: `core/analytics/AppNavigator.kt` (or `core/ui/AppNavigator.kt` — keep consistent with
existing `core/ui` helpers)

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

Features inject `AppNavigator` and use it instead of calling `startActivity` directly.

### 11. Screen declarations (per feature)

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

### 12. Action logging in features

Each feature injects `AnalyticsTracker` and logs actions using `AnalyticsEventNames` /
`AnalyticsParam` constants. Examples:

```kotlin
// SplashViewModel
analyticsTracker.logEvent(AnalyticsEventNames.CONSENT_RESOLVED, mapOf(
    AnalyticsParam.RESULT to "granted",
))

// OnboardingViewModel — page view
analyticsTracker.logEvent(AnalyticsEventNames.ONBOARDING_PAGE_VIEW, mapOf(
    AnalyticsParam.PAGE_INDEX to pageIndex,
    AnalyticsParam.SCREEN_NAME to OnboardingActivity.analyticsScreenName,
))

// SettingsViewModel — row click
analyticsTracker.logEvent(AnalyticsEventNames.SETTINGS_ROW_CLICK, mapOf(
    AnalyticsParam.ITEM_ID to rowId,
    AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName,
))
```

Never pass raw user data (email, phone, token) as param values.

## BigQuery readiness

Firebase Analytics → BigQuery link is enabled in **Firebase Console → Project settings →
Integrations → BigQuery → Link**.

Once linked:

- Dataset: `analytics_<property_id>` in the linked GCP project.
- Table: `events_YYYYMMDD` (daily) + `events_intraday_YYYYMMDD` (streaming, if enabled).
- Event names map to `event_name`; params map to the `event_params` ARRAY column.
- First export can take up to 48 hours after linking.

Backend / dashboard queries rely on the stable names in `AnalyticsEventNames` and `AnalyticsParam`.
**Never rename** these constants after production rollout — doing so breaks historical queries.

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
| `AnalyticsEventTest` | name and params stored correctly |
| `NoOpAnalyticsTrackerTest` | all methods callable without exception |
| `BundleMapperTest` | String/Int/Long/Float/Double/Boolean/null/unknown types; Boolean→Long |
| `FirebaseAnalyticsTrackerTest` | `logScreenView` creates correct bundle; blank name throws |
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
rg 'FirebaseAnalyticsTracker|AnalyticsNavigationLogger|AnalyticsEventNames|AnalyticsParam' \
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
- [ ] All feature screens implement `AnalyticsScreen` with a hardcoded `analyticsScreenName`.
- [ ] Missing `analyticsScreenName` is a compile-time error (interface not implemented).
- [ ] `AnalyticsEventNames` and `AnalyticsParam` are the only source of event/param strings.
- [ ] No PII is logged in any analytics call.
- [ ] All unit tests pass (`testDebugUnitTest`).
- [ ] `lintDebug`, `ktlintCheck`, `detekt` pass without new errors.
