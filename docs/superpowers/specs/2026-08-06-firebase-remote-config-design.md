# Firebase Remote Config — adflow show-interval gaps

## Context

`WzBaseApplication` currently registers adflow placements on startup and refreshes the optional
`RemoteConfig` seam (used for the `ads_enabled` kill-switch in `AdServeGate`). The `RemoteConfig`
interface ships with a `NoOpRemoteConfig` so the base runs standalone; real apps bind a provider.

adflow exposes show intervals ("gaps" between fullscreen ads) via
`AdFlow.updateShowIntervals { ... }`. The scope has four fields (defaults in adflow):

| Field | Default |
|---|---|
| `interstitialAfterInterstitial` | 30 s |
| `appOpenAfterAppOpen` | 30 s |
| `interstitialAfterAppOpen` | 6 s |
| `appOpenAfterInterstitial` | 6 s |

## Goal

Provide all four gap values from Firebase Remote Config and apply them once at app startup
(after the RC fetch), so gaps can be tuned remotely without a release.

## Scope / non-goals

- In scope: Google Services plugin + Firebase Remote Config dependency, a real `RemoteConfig`
  implementation, four gap keys mapped to adflow show intervals, startup-only application.
- Out of scope: realtime (onConfigUpdateListener) gap updates, Crashlytics/Analytics/FCM.

## Architecture

```
WzBaseApplication.onCreate()
  ├── initializeAdFlow()                     // register placements (unchanged)
  └── applicationScope.launch {
        settingsRepository.recordLaunch()
        remoteConfig.refresh()               // Firebase fetchAndActivate (NoOp no-op)
        showIntervalApplier.apply()          // read 4 gap keys → AdFlow.updateShowIntervals
        entitlementRepository.connect(emptyList())
      }
```

### Dependencies

- `gradle/libs.versions.toml`: add `firebaseBom`, `googleServices` versions; `firebase-bom`,
  `firebase-config`, `kotlinx-coroutines-play-services` libraries; `google-services` plugin.
- Root `build.gradle.kts`: `alias(libs.plugins.google.services) apply false`.
- `app/build.gradle.kts`: apply `com.google.gms.google-services`; add
  `implementation(platform(libs.firebase.bom))`, `implementation(libs.firebase.config)`,
  `implementation(libs.kotlinx.coroutines.play.services)`.
- `app/google-services.json` (git-ignored; template at repo root) — required by the plugin.

### Components

1. **`FirebaseRemoteConfig : RemoteConfig`** (`remoteconfig/FirebaseRemoteConfig.kt`, `@Singleton`):
   wraps `FirebaseRemoteConfig.getInstance()`.
   - `getBoolean/getString/getLong`: return the current value when the key is known, else the
     caller's `default` (key presence checked via `getKeysByPrefix("")`).
   - `observeBoolean`: `callbackFlow` + `addOnConfigUpdateListener`, re-emits after activation.
   - `refresh()`: `fetchAndActivate()`; errors are swallowed (keep defaults).
   - Bound via a new `FirebaseRemoteConfigModule` (`@Binds @Singleton`) so the existing
     `Optional<RemoteConfig>` becomes present and the `ads_enabled` kill-switch works unchanged.

2. **`AdShowIntervalKeys`** (`ads/AdShowIntervalKeys.kt`): the four key names
   (`ad_gap_interstitial_after_interstitial`, `ad_gap_app_open_after_app_open`,
   `ad_gap_interstitial_after_app_open`, `ad_gap_app_open_after_interstitial`).

3. **`AdShowGaps`** (`ads/AdShowGaps.kt`): data holder of the four values (as `Duration`, ms
   inputs) with defaults matching adflow's built-ins (30 s / 30 s / 6 s / 6 s).

4. **`ShowIntervalApplier`** (`ads/ShowIntervalApplier.kt`, `@Singleton`, injected with
   `Optional<RemoteConfig>`):
   - `suspend fun apply()`: no-op when RC is absent; otherwise reads the four keys (millis,
     defaulting per `AdShowGaps`), then `AdFlow.updateShowIntervals { applyGaps(gaps) }`.
   - `internal suspend fun gapsFrom(config)` and `internal fun ShowIntervalScope.applyGaps(gaps)`
     extracted as pure, testable logic.

### Wiring

`WzBaseApplication` injects `ShowIntervalApplier` and calls `apply()` after `remoteConfig.refresh()`
inside the existing startup coroutine.

## Error handling

- RC fetch failure → `fetchAndActivate()` throws → caught in `refresh()` → defaults kept.
- RC absent (base standalone) → `apply()` no-op, adflow keeps its built-in gap defaults.
- Key missing on server → `getLong(key, default)` returns the app default.

## Testing

- `ShowIntervalApplierTest`:
  - `gapsFrom` maps the four keys to the four fields and falls back to defaults for missing keys.
  - `applyGaps` writes the four values onto a `ShowIntervalScopeImpl`.
  - No-op when the RC optional is empty.
- `FirebaseRemoteConfig` stays thin and is not unit-tested (requires Firebase runtime).

## Verification

```
./gradlew testDebugUnitTest ktlintCheck detekt lintDebug
```

`app/google-services.json` must exist (user-provided, git-ignored) for the build to pass.

## Open items

- Exact Google Services plugin version must be compatible with AGP 9.2.1 (verify at implementation).
- If `FirebaseRemoteConfig.getKeysByPrefix` is unavailable in the resolved SDK, fall back to
  `setDefaultsAsync` for the known keys and read via plain getters.
