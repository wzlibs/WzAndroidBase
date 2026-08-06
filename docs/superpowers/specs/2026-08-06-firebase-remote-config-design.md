# Firebase Remote Config — adflow show-interval gaps

## Context

`WzBaseApplication` currently registers adflow placements on startup and refreshes the `RemoteConfig`
seam (used for the `ads_enabled` kill-switch in `AdServeGate`). `RemoteConfig` is a required binding
backed by Firebase; other providers implement the same interface and bind it themselves.

adflow exposes show intervals ("gaps" between fullscreen ads) via
`AdFlow.updateShowIntervals { ... }`. The scope has four fields (defaults in adflow):

| Field | Default |
|---|---|
| `interstitialAfterInterstitial` | 30 s |
| `appOpenAfterAppOpen` | 30 s |
| `interstitialAfterAppOpen` | 6 s |
| `appOpenAfterInterstitial` | 6 s |

## Goal

Provide the four gap values from Firebase Remote Config through a generic, reusable remote-config
infrastructure: fetched values are cached in SharedPreferences, applied immediately on startup from
the cache, and re-applied after each fetch. Future configs only need to add a key + an applier.

## Scope / non-goals

- In scope: Google Services plugin + Firebase Remote Config dependency, a real `RemoteConfig`
  implementation, a SharedPreferences-backed `RemoteConfigStore` cache, a generic applier registry,
  four gap keys mapped to adflow show intervals.
- Out of scope: realtime (onConfigUpdateListener) gap updates, Crashlytics/Analytics/FCM.

## Architecture

```
WzBaseApplication.onCreate()
  ├── initializeAdFlow()                                 // register placements (unchanged)
  ├── applierDispatcher.applyAll(remoteConfigStore)      // apply cached SharedPreferences now
  └── applicationScope.launch {
        settingsRepository.recordLaunch()
        remoteConfig.refresh()                           // fetch → saveAll into store
        applierDispatcher.applyAll(remoteConfigStore)    // re-apply fresh values
        entitlementRepository.connect(emptyList())
      }
```

Data flow: Firebase `refresh()` → `RemoteConfigStore.saveAll()` (SharedPreferences + in-memory
snapshot) → appliers read the store synchronously.

### Dependencies

- `gradle/libs.versions.toml`: add `firebaseBom`, `googleServices` versions; `firebase-bom`,
  `firebase-config`, `kotlinx-coroutines-play-services` libraries; `google-services` plugin.
- Root `build.gradle.kts`: `alias(libs.plugins.google.services) apply false`.
- `app/build.gradle.kts`: apply `com.google.gms.google-services`; add
  `implementation(platform(libs.firebase.bom))`, `implementation(libs.firebase.config)`,
  `implementation(libs.kotlinx.coroutines.play.services)`.
- `app/google-services.json` (git-ignored; template at repo root) — required by the plugin.

### Components

1. **`RemoteConfigStore`** (`remoteconfig/RemoteConfigStore.kt`): synchronous cache interface —
   `getBoolean/getString/getLong` (with defaults), `observeString`, `saveAll`.

2. **`SharedPreferencesRemoteConfigStore`** (`remoteconfig/SharedPreferencesRemoteConfigStore.kt`,
   `@Singleton`): SharedPreferences-backed implementation keeping an in-memory `StateFlow` snapshot
   in sync with disk, so reads are synchronous and survive process restarts.

3. **`RemoteConfigApplier`** (`remoteconfig/RemoteConfigApplier.kt`): `fun interface`
   `apply(store: RemoteConfigStore)`. Implementations are collected via Hilt `@IntoSet` — adding a
   new remote config = add a key constant and register an applier.

4. **`RemoteConfigApplierDispatcher`** (`remoteconfig/RemoteConfigApplierDispatcher.kt`,
   `@Singleton`): injects `Set<RemoteConfigApplier>` (param annotated `@JvmSuppressWildcards` to
   match Dagger's exact `Set` provision) and runs all of them against the store.

5. **`FirebaseRemoteConfig : RemoteConfig`** (`remoteconfig/FirebaseRemoteConfig.kt`, `@Singleton`):
   wraps `FirebaseRemoteConfig.getInstance()`; `refresh()` runs `fetchAndActivate()` then
   `store.saveAll(getKeysByPrefix(""))`; reads and `observeBoolean` go through the store. Bound via
   `FirebaseRemoteConfigModule` (`@Binds @Singleton`) as the app's only `RemoteConfig` — there is no
   optional binding or NoOp default.

6. **`RemoteConfigStoreModule`** (`remoteconfig/di/RemoteConfigStoreModule.kt`): provides the
   store (`@ApplicationContext`).

7. **`AdShowIntervalKeys`** (`ads/AdShowIntervalKeys.kt`): the four key names
   (`ad_gap_interstitial_after_interstitial`, `ad_gap_app_open_after_app_open`,
   `ad_gap_interstitial_after_app_open`, `ad_gap_app_open_after_interstitial`).

8. **`AdShowGaps`** (`ads/AdShowGaps.kt`): data holder of the four values (as `Duration`, ms
   inputs) with defaults matching adflow's built-ins (30 s / 30 s / 6 s / 6 s).

9. **`ShowIntervalApplier`** (`ads/ShowIntervalApplier.kt`): `RemoteConfigApplier` that maps the
   four keys from the store onto `AdFlow.updateShowIntervals { applyGaps(gaps) }`. Registered via
   `@Binds @IntoSet` in `AdsModule`.

### Wiring

`WzBaseApplication` injects `RemoteConfigStore` + `RemoteConfigApplierDispatcher`; it applies all
appliers synchronously at startup (cached SharedPreferences values) and again inside the startup
coroutine after `remoteConfig.refresh()`.

## Error handling

- RC fetch failure → `fetchAndActivate()` throws → caught in `refresh()` → cache keeps last values.
- Key missing on server → store getters return the caller's `default`.
- Malformed cached value → `toLongOrNull`/`toBooleanStrictOrNull` fall back to the `default`.

## Testing

- `SharedPreferencesRemoteConfigStoreTest` (Robolectric): defaults, persistence across instances,
  strict boolean parsing, `observeString`.
- `ShowIntervalApplierTest`: `gapsFrom` maps the four keys + falls back to defaults; `applyGaps`
  writes values onto a fake `ShowIntervalScope`.
- `RemoteConfigApplierDispatcherTest`: dispatcher runs every registered applier with the store.
- `FirebaseRemoteConfig` stays thin and is not unit-tested (requires Firebase runtime).

## Verification

```
./gradlew testDebugUnitTest ktlintCheck detekt lintDebug
```

`app/google-services.json` must exist (user-provided, git-ignored) for the build to pass.

## Resolved during implementation

- Google Services plugin `4.5.0` verified compatible with AGP 9.2.1 (build succeeds).
- `FirebaseRemoteConfig.getKeysByPrefix("")` is available in `firebase-config` 23.1.0.
- The Firebase class name clash (`FirebaseRemoteConfig`) is resolved with an import alias
  (`as FirebaseConfig`).
- `SharedPreferences.Editor` has no `putAll`; values are written key by key.
- Hilt KSP generates `Set<? extends T>` for a Kotlin covariant `Set<T>` constructor param, which
  does not match Dagger's exact `Set<T>` multibinding provision — fixed with
  `@JvmSuppressWildcards` at the type-use position.
- The `@BindsOptionalOf RemoteConfig` seam and `NoOpRemoteConfig` were removed once Firebase became
  the app's single provider; other providers implement `RemoteConfig` and bind it themselves.
