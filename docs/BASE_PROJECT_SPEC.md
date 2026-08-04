# WzBaseProject — Base Project Specification (Single Source of Truth)

_Created: 2026-08-04. This document is the authoritative, self-contained spec for building the WzAndroidBase base project from scratch. Any person or AI taking a task must follow this spec and must NOT need to ask clarifying questions — every decision, version, structure, flow, and acceptance criterion is recorded here._

## §1 Overview

### 1.1 Goals

Build an **Android Native Base Project** (MVVM architecture, XML + ViewBinding) that serves as the common foundation for the company's Android apps.

- Easy to reuse across projects: clone → change app identity → ship.
- Easy to extend and maintain.
- Avoids rewriting common functionality (auth, network, theme, settings, third-party integrations).
- Production-ready for Google Play release.

### 1.2 Core principle: default-first

Every feature ships with a working default implementation. A new project should only need to change content + configuration (app name, package, colors, API endpoints, keys) — not rewrite plumbing.

### 1.3 How to use this spec

1. **Read this entire document** before doing anything.
2. Execute work in **Phases P0–P4** (§9), in order.
3. Follow the **task-handoff workflow** in §10 for any task assigned to a separate person/AI.
4. When done, this spec is the definition of "Done" — verify against §9 checklists.

### 1.4 Source cleanup

The existing repository content (Compose-based modules under `app/`, `core/`, `billing-library/`, `build-logic/`, `docs/superpowers/`) is **discarded**. The project is rebuilt from scratch as XML + ViewBinding. Existing docs under `docs/superpowers/` are **superseded** and must not be referenced as authority.

## §2 Tech Stack (pinned versions)

| Component | Version |
|---|---|
| Gradle | 9.4.1 (wrapper) |
| Android Gradle Plugin (AGP) | 9.2.1 |
| Kotlin | 2.3.20 |
| KSP | 2.3.2 |
| JDK | 21 |
| minSdk | 24 |
| compileSdk / targetSdk | 37 |
| androidx core-ktx | 1.19.0 |
| appcompat | 1.7.1 |
| Material (com.google.android.material) | 1.14.0 |
| androidx fragment-ktx | 1.8.9 |
| androidx activity-ktx | 1.13.0 |
| lifecycle (viewmodel/runtime/process) | 2.11.0 |
| Navigation Component | 2.x latest stable as of implementation |
| Retrofit | 3.0.0 |
| OkHttp | 5.4.0 |
| kotlinx-serialization-json | 1.11.0 |
| Room | latest stable as of implementation |
| DataStore Preferences | 1.2.1 |
| androidx security-crypto | latest stable as of implementation |
| Hilt | 2.60.1 |
| kotlinx-coroutines | 1.11.0 |
| Turbine (test) | 1.2.1 |
| MockWebServer (test) | 5.4.0 |
| junit / androidx-junit / espresso | 4.13.2 / 1.3.0 / 3.7.0 |
| Firebase (analytics, crashlytics, config, messaging) | latest stable as of implementation |
| Google Play In-App Review | latest stable as of implementation |
| **adflow** (internal ads lib, JitPack) | `com.github.wzlibs.adflow:core` / `:admob` — **v1.0.0-alpha05** |
| **billing_library** (internal billing lib, JitPack) | `com.github.wzlibs:billing_library:v1.0.0` |
| ktlint / detekt | latest stable as of implementation |

### 2.1 Internal libraries (JitPack)

Both internal libs are published on **JitPack** (not Maven Central), so every Gradle module
that uses them needs the JitPack repository in `dependencyResolutionManagement`.

| Library | Purpose | Coordinate | Source |
|---|---|---|---|
| **adflow** | Ad management (Interstitial, App Open, Rewarded, Native, Banner); state-first `StateFlow<AdState>`; waterfall + retry; AdMob impl | `com.github.wzlibs.adflow:core:v1.0.0-alpha05` (API) + `com.github.wzlibs.adflow:admob:v1.0.0-alpha05` (AdMob impl) | https://github.com/wzlibs/adflow (RELEASING.md: tag → JitPack) |
| **billing_library** | Google Play Billing wrapper (connect, query products+purchases, purchase, restore, consume/acknowledge, optional Adjust IAP tracking) | `com.github.wzlibs:billing_library:v1.0.0` | https://github.com/wzlibs/billing_library (RELEASING.md: tag → JitPack) |

**Publishing workflow (maintainer-only, both repos):** bump version in `gradle.properties` to match
tag-without-`v` → commit → tag `vX.Y.Z` → push tag → trigger JitPack via
`curl https://jitpack.io/com/github/wzlibs/.../<module>/<tag>/<module>-<tag>.pom`. JitPack maps
version = tag without `v` prefix; publication version must match or JitPack returns 404 even though
build log says "ok".

All version numbers live in **one place**: `gradle/libs.versions.toml`. No hardcoded versions in module build files. Never write "latest" — pin exact versions at implementation time.

## §3 Architecture & Modules

### 3.1 Principles

- **MVVM + Clean Architecture**: UI layer (Activity/Fragment/ViewModel) → domain/business logic → data layer (Repository) → remote/local sources.
- **Unidirectional data flow**: UI observes `StateFlow` from ViewModel; events (one-shot) flow through a `Channel`/`SharedFlow`; user intents call ViewModel methods.
- **Multi-module** with strict dependency direction: `app → feature:* → core:*`. `core:*` modules never depend on each other except `core:common` (which depends on nothing Android-specific beyond KTX).
- **Dependency Injection**: Hilt everywhere. Each module exposes its own Hilt module; `app` assembles.

### 3.2 Dependency graph

```
:app
 └── feature:splash, feature:onboarding, feature:auth, feature:home, feature:settings
        └── core:ui, core:network, core:datastore, core:database, core:ads, core:billing, core:common
               └── core:common
```

`core:designsystem` (resources) is depended on by all feature modules.
`core:ads` depends on **adflow** (JitPack); `core:billing` depends on **billing_library** (JitPack).

### 3.3 Module list & responsibilities

| Module | Responsibility |
|---|---|
| `:app` | Application entry (`WzBaseApplication` + Hilt), main navigation graph, DI assembly, release config. |
| `:core:common` | Pure utilities: `Result`/`ApiResult` wrappers, extension functions, dispatchers, logging, `@ApplicationScope` qualifier, connectivity monitor. |
| `:core:designsystem` | XML resources: colors, dimens, drawables, styles/themes (light/dark), common layouts. |
| `:core:ui` | `BaseActivity`, `BaseFragment`, `BaseViewModel`, `BaseAdapter`, shared dialogs/loading/error views, ViewBinding helpers. |
| `:core:network` | Retrofit/OkHttp setup, auth interceptor, token provider, error mapper, base response handling, network monitor. |
| `:core:datastore` | DataStore Preferences wrapper + encrypted storage (Security-Crypto) for secrets/tokens. |
| `:core:database` | Room database, entities, DAOs, migrations, seeding. |
| `:feature:splash` | Splash screen + startup routing decision. |
| `:feature:onboarding` | First-launch onboarding (skip logic stored in DataStore). |
| `:feature:auth` | Login/register, token storage/refresh, logout, auto-login. |
| `:feature:home` | Main screen with BottomNavigation + placeholder feature tabs. |
| `:feature:settings` | Settings: theme, language, terms/version/about, rate app, logout. |
| `:core:ads` | Ad seam + **adflow** wrapper: `AdGateway`/`AdManager` on top of adflow; `PremiumGate` gating; Remote Config kill-switch. |
| `:core:billing` | Billing seam + **billing_library** wrapper: `BillingRepository`, `EntitlementRepository`, `PremiumGate`; no direct Google Billing usage. |

## §4 Module Details

### 4.1 `:core:common`

Pure Kotlin/Android-free (except androidx KTX) helpers.

- `ApiResult<T>` (or `Resource<T>`): sealed — `Success`, `Error(code, message, cause)`.
- `AppError`: sealed — `Network`, `Timeout`, `Server`, `Auth`, `Business(code, message)`, `Unknown`.
- `DispatcherProvider`: `io()/main()/default()` abstraction for testability.
- `Logger` interface + `LogcatLogger` impl.
- `@ApplicationScope` CoroutineScope qualifier (bound to app lifetime).
- `ConnectivityMonitor`: observes network state, exposes `StateFlow<Boolean> isOnline`.

### 4.2 `:core:designsystem`

All UI resources in one module.

- Colors (`colors.xml`), dimens (`dimens.xml`), styles (`themes.xml` + `values-night/themes.xml`).
- App theme derived from Material 3; day/night variants.
- Shared drawables (launcher icon, common icons, placeholder).
- Common layouts: `view_loading.xml`, `view_empty.xml`, `view_error.xml` (reusable via `<include>` or custom views).

### 4.3 `:core:ui`

Reusable UI plumbing (XML + ViewBinding).

- `BaseActivity<VB : ViewBinding>`: injects binding, registers ViewModel via `by viewModels()`, handles base events (loading, error snackbar, retry).
- `BaseFragment<VB : ViewBinding>`: same pattern for fragments.
- `BaseViewModel`: exposes `StateFlow<UiState>`, one-shot event `Channel`/`SharedFlow`, coroutine helpers (`viewModelScope.launch`), `loading` handling.
- `UiState`: generic sealed — `Idle`, `Loading`, `Success(data)`, `Error(message, retry?)`.
- `BaseAdapter<T>`: `ListAdapter` wrapper with `DiffUtil` ready.
- Common widgets: `LoadingDialog`, `ErrorRetryView`, `EmptyView`, `SnackbarHelper`.
- ViewBinding utilities: binding lifecycle extension.

### 4.4 `:core:network`

- Retrofit + OkHttp + kotlinx-serialization converter.
- `AuthInterceptor`: injects `Bearer <token>` from `TokenProvider`; auto-refreshes token on 401 (single-flight refresh).
- `TokenProvider` interface: implemented in `:core:datastore` (or `:app`), provides access/refresh token.
- `safeApiCall` helper: wraps suspend calls → `ApiResult`, maps exceptions via `ErrorMapper`.
- `ErrorMapper`: Retrofit/IOException → `AppError` (network/timeout/server/business from response envelope).
- `NetworkModule` (Hilt): provides Retrofit, OkHttp, converters, `NetworkMonitor`.
- Base API response envelope support: `{ code, message, data }` handled by a generic `ApiResponse<T>` deserializer.

### 4.5 `:core:datastore`

- `DataStoreConfig`: DataStore Preferences singleton, app settings (theme, language, onboarding-done, notification prefs).
- `EncryptedStore`: Security-Crypto wrapper for secrets (auth token, refresh token) — never store tokens in plain DataStore.
- `AuthPreferences`: high-level `TokenProvider` impl reading/writing encrypted token store, exposing `accessToken/refreshToken` as `Flow<String?>` and suspend setters.
- `DataStoreModule` (Hilt): provides both stores.
- Migration strategy: versioned keys; handle `IOException` on read (return defaults) and rethrow-safe on write (documented).

### 4.6 `:core:database`

- Room database: `AppDatabase` with version + migration strategy (documented per change).
- Example entities + DAOs demonstrating the pattern (e.g. cached user profile, recent searches).
- `CacheRepository` pattern: remote-first, cache fallback; expose as `Flow`.
- Provide `@Provides` database instance via Hilt.

### 4.7 `:feature:splash`

- `androidx.core.splashscreen` for system splash.
- After splash: read login state + onboarding flag from DataStore → route to Onboarding / Auth / Home.
- Handles deep-link intent if present (see §5.1).

### 4.8 `:feature:onboarding`

- First-launch pager with N pages + "Skip" + "Get started".
- On finish → persist `onboarding_done = true` in DataStore → navigate to Auth/Home.
- Skipped state persisted so it shows only once.

### 4.9 `:feature:auth`

- Login screen: email + password form, validation, loading, error display, "forgot password" link (placeholder), register link.
- Register screen: name/email/password/confirm.
- ViewModels call auth repository (network) → on success persist tokens via `AuthPreferences` → navigate to Home.
- Logout: clear tokens + navigate to Auth.
- Auto-login: on app start, if valid token exists → skip Auth.
- Token refresh handled by network layer (single-flight).

### 4.10 `:feature:home`

- Main screen: `BottomNavigationView` with 2–3 placeholder tabs (e.g. Home, Profile, Settings-link).
- Each tab = placeholder fragment demonstrating the Base pattern.
- Top app bar, logout action.

### 4.11 `:feature:settings`

- Settings list (Material `Preference`-style or simple list):
  - Theme: System / Light / Dark.
  - Language: follow system / English / Vietnamese (runtime locale switch).
  - Rate this app (In-App Review seam).
  - Check for updates (Update checker seam).
  - Terms of Service / Privacy Policy links (placeholder URLs).
  - App version display.
  - Logout.
- Persists to DataStore; theme/locale applied immediately.

### 4.12 `:core:ads`

Ad plumbing on top of **adflow**.

- `AdGateway` seam: models ad placements (`interstitial`, `banner`, `rewarded`), exposes
  `StateFlow<AdState>` per placement, `load()/show()` methods.
- `AdFlowGateway` impl: configures adflow placements with ad unit IDs from BuildConfig
  (test IDs in debug, real IDs in release).
- `PremiumGate` gate: `isPremiumBlocking()` → if premium, ads never load/show.
- Remote Config kill-switch: `isAdsEnabled()` → if false, gateway is a no-op.
- Hilt module binds `AdGateway` → `AdFlowGateway` (or a `NoOpAdGateway` when disabled).

### 4.13 `:core:billing`

Billing plumbing on top of **billing_library**.

- `BillingRepository` seam: exposes product config, `entitlement` state
  (`Flow<EntitlementState>`: Free/Unknown/Premium), `purchase()`, `restorePurchases()`,
  purchase-update listener.
- Impl wraps `BillingLibrary` (from `billing_library`) via Hilt.
- `EntitlementRepository` + `PremiumGate`: `isPremiumBlocking()` derived from entitlement state;
  cache result offline.
- Hilt module provides the `BillingLibrary` instance + repository.
- Direct `com.android.billingclient` usage is forbidden outside `:core:billing`.

## §5 Cross-Cutting Flows

### 5.1 App startup flow

```
Cold start → Splash (system splashscreen)
  ├─ if !onboarding_done → Onboarding → (persist) → Auth
  ├─ else if !authenticated → Auth
  └─ else → Home
Deep-link intent is consumed at Splash and routed after auth gate.
```

### 5.2 Auth / token flow

- Login: `AuthRepository.login()` → store tokens (encrypted) → `isAuthenticated` → Home.
- Every API call: `AuthInterceptor` attaches token.
- 401 → single-flight refresh using refresh token → retry original request once → else force logout to Auth.
- Logout: clear tokens, clear cache, navigate to Auth (clear back stack).

### 5.3 Theme / language runtime switch

- Theme setting stored in DataStore → `AppCompatDelegate.setDefaultNightMode()`.
- Locale setting → `AppCompatDelegate.setApplicationLocales()` with `values-en`/`values-vi` resources.
- Both applied immediately; persisted; respected on next launch.

### 5.4 Global error handling

- ViewModel emits error into `UiState.Error` → UI shows `Snackbar`/`ErrorRetryView`.
- Network-layer errors mapped to user-friendly messages via string resources.
- No unhandled coroutine exceptions: all launches use exception handlers that route to error state.

## §6 Third-Party Integrations (Seam + real SDK)

Each service has: **seam interface** (in `:core:*`), **real implementation** (in `:app` or a `:core:<svc>` module), and a **Hilt binding** so the app picks the real impl. Seams keep the base lightweight; a new project can swap impls.

### 6.1 Analytics (Firebase Analytics)
- Seam: `AnalyticsTracker` interface (`logEvent(name, params)`, `setUserId`, `logScreenView`).
- Impl: `FirebaseAnalyticsTracker` (real SDK, initialized in `WzBaseApplication`).
- Requires `google-services.json` — see §7.5. Base provides a documented placeholder flow.

### 6.2 Crash Reporting (Firebase Crashlytics)
- Enabled via Firebase plugin in `:app`. No seam required; built-in.

### 6.3 Remote Config (Firebase Remote Config)
- Seam: `RemoteConfigProvider` interface (`getBoolean/getString/getLong`, `observe()`).
- Impl: `FirebaseRemoteConfigProvider`.
- **Kill-switch**: `feature_enabled_<name>` boolean fetched from Remote Config; feature gates read it; default `true` when not configured.

### 6.4 Update Checker
- Seam: `UpdateChecker` interface (`check()` → `UpdateStatus` sealed: `Required`, `Available`, `UpToDate`).
- Impl: queries Play Store version or remote config pinned version.
- UI: `UpdateDialog` with force-update (non-dismissable) and optional-update (dismissable) variants.

### 6.5 Rate App (Google Play In-App Review)
- Seam: `RateApp` interface (`launch(activity)`).
- Impl: `PlayInAppReview` using `ReviewManager`.
- Triggered from Settings, throttled by launch count stored in DataStore.

### 6.6 In-App Billing
- **Library: `billing_library`** (`com.github.wzlibs:billing_library:v1.0.0`) — wraps Google Play Billing; base project must NOT touch the BillingClient directly.
- Seam: `BillingRepository` interface exposing product config + purchase flow (based on `BillingLibrary` API: `connect()`, `queryProductDetailsAndPurchases()`, `purchase()`, `restorePurchases()`, purchase-update listener).
- Impl: `BillingLibrary` impl (`GooglePlayBillingLibrary`) provided via Hilt.
- Use case in base: "Premium / Remove Ads" entitlement; `PremiumGate` interface checks entitlement; default impl = free.

### 6.7 Ads
- **Library: `adflow`** (`com.github.wzlibs.adflow:core` + `:admob`) — AdMob is the ad network; base project must NOT use Google AdMob APIs directly.
- Seam: `AdGateway` interface wrapping adflow placement(s): interstitial / banner / rewarded; exposes `StateFlow<AdState>` per placement.
- Impl: `AdFlowGateway` using adflow placements with test ad unit IDs in debug, real IDs via BuildConfig for release.
- Gated by `PremiumGate` (no ads for premium) + Remote Config kill-switch.
- Note: adflow also ships `adflow-compose` — **not used** in this base (XML + ViewBinding only).

### 6.8 Push Notifications (FCM)
- Seam: `PushNotificationHandler` interface (`onMessageReceived`, `handleNotificationTap`).
- Impl: FCM `FirebaseMessagingService` real SDK.
- Token registration to backend is a placeholder (no backend in base).

## §7 Build & Release

### 7.1 Gradle structure
- Root: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`.
- `build-logic/`: convention plugins (`wz.android.application`, `wz.android.library`, `wz.kotlin`, `wz.hilt`, `wz.room`, `wz.test`) applied by all modules — no duplicated build config.

### 7.2 Signing
- `keystore.properties` (git-ignored) holds `storeFile/storePassword/keyAlias/keyPassword`.
- Release build type reads it; debug uses default debug keystore.
- CI: signing via environment variables or secrets (see §8).

### 7.3 R8 / ProGuard
- minify + shrinkResources on release.
- Rules for Retrofit/kotlinx-serialization/Room/Hilt/Firebase/AdMob kept in `proguard-rules.pro` + consumer rules in each library module.
- `resConfigs` limits locales to supported set (en, vi).

### 7.4 Versioning
- `versionCode`/`versionName` from `gradle.properties` or `libs.versions.toml`, consumed in `:app/build.gradle.kts`.

### 7.5 Secrets / keys policy
- **Never commit** secrets: `google-services.json`, `keystore.properties`, API keys, AdMob app IDs.
- Spec provides `google-services.json.example` + documented steps to obtain real file.
- Debug: AdMob test IDs + Firebase debug config. Release: real IDs via BuildConfig fields.
- JitPack repo access needs `maven("https://jitpack.io")` in `dependencyResolutionManagement`
  (see §2.1) — no credentials required.

### 7.6 AAB
- Release produces App Bundle (`bundleRelease`), ready for Play Console; upload `mapping.txt` for Crashlytics.

## §8 Testing & CI

### 8.1 Test levels per module
| Module | Tests |
|---|---|
| `:core:common` | Unit: `ApiResult`/`AppError` mapping, extensions. |
| `:core:network` | Unit + MockWebServer: interceptor, refresh flow, error mapper. |
| `:core:datastore` | Unit: preferences store (fake DataStore), token store. |
| `:core:database` | Instrumented: DAOs, migrations (Room testing). |
| `:core:ui` | Unit: `BaseViewModel` state/event; Robolectric or instrumented for bindings. |
| `:core:ads` | Unit: `PremiumGate` gating, kill-switch, `AdFlowGateway` state mapping (no real ad load in tests). |
| `:core:billing` | Unit: entitlement state derivation, offline cache, `PremiumGate`; fake `BillingLibrary` for repository tests. |
| `:feature:*` | Unit: ViewModel with `MainDispatcherRule` + Turbine; UI tests (Espresso) for critical flows (login, onboarding, settings). |
| `:app` | Smoke UI test: launch → splash → home. |

### 8.2 Conventions
- ViewModels tested with Turbine (collect `StateFlow`) + fake repositories.
- Network tested with `MockWebServer`.
- `MainDispatcherRule` for coroutine dispatcher control.

### 8.3 Lint & style
- ktlint (format) + detekt (static analysis) wired into `check`.
- AGP lint; `lint { abortOnError = true }` in release.

### 8.4 CI (GitHub Actions)
Pipeline on PR + push to `main`:
1. `./gradlew check` (unit tests + lint + ktlint + detekt).
2. `./gradlew assembleDebug`.
3. Optional: instrumented tests on a managed device (API 35/37).
4. On tag release: `./gradlew bundleRelease` + upload artifact + mapping.
Commands that must work locally:
```
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lint ktlintCheck detekt
```

## §9 Acceptance Criteria by Phase

Each phase is "Done" only when **all** its criteria pass. Use as review checklist when picking up a task.

### Phase 0 — Scaffolding (Done =)
- [ ] Old source removed; fresh Gradle project `WzBaseProject`/`com.wz.base` builds.
- [ ] `libs.versions.toml` + `build-logic` convention plugins in place; all modules use them.
- [ ] Version catalog has no "latest" — all pinned.
- [ ] `./gradlew assembleDebug` green from clean checkout.
- [ ] Lint/ktlint/detekt green on empty skeleton.
- [ ] README + AGENTS.md updated for clone-and-rename workflow.

### Phase 1 — Core + architecture (Done =)
- [ ] All `core:*` modules exist with responsibilities per §3.3 (`core:common`, `core:designsystem`, `core:ui`, `core:network`, `core:datastore`, `core:database`, `core:ads`, `core:billing`).
- [ ] Dependency direction enforced (no `core:*` depends on `feature:*` or `:app`).
- [ ] `:core:ui` Base classes compile and are used by at least one feature.
- [ ] Hilt wiring works end-to-end in `:app`.
- [ ] Unit tests present for common/network/datastore.

### Phase 3 — Third-party (Done =)
- [ ] All §6 seams exist as interfaces; real impls wired via Hilt.
- [ ] `:core:ads` uses **adflow** (no direct AdMob); test IDs in debug; no ads for premium.
- [ ] `:core:billing` uses **billing_library** (no direct BillingClient); entitlement toggles ads off.
- [ ] Remote Config kill-switch honored by at least one gated feature.
- [ ] Update checker shows force/optional dialog.
- [ ] Rate app appears per throttle rules.
- [ ] FCM receives message + handles tap (documented test path).
- [ ] Crashlytics/Analytics report events; verify via test events in debug.
- [ ] No secret committed; `google-services.json.example` + instructions present.

### Phase 2 — Common features (Done =)
- [ ] Splash routing works (onboarding → auth → home decision per §5.1).
- [ ] Onboarding shows once; skip persisted.
- [ ] Auth: login, register, logout, auto-login, refresh-on-401 all functional.
- [ ] Home BottomNav renders placeholder tabs.
- [ ] Settings: theme + language switch applied immediately and persisted.
- [ ] Global error/loading UX present (snackbar/retry/empty).
- [ ] ViewModel tests for splash/onboarding/auth/settings with Turbine.

### Phase 3 — Third-party (Done =)
- [ ] All §6 seams exist as interfaces; real impls wired via Hilt.
- [ ] `:core:ads` uses **adflow** (no direct AdMob); test IDs in debug; no ads for premium.
- [ ] `:core:billing` uses **billing_library** (no direct BillingClient); entitlement toggles ads off.
- [ ] Remote Config kill-switch honored by at least one gated feature.
- [ ] Update checker shows force/optional dialog.
- [ ] Rate app appears per throttle rules.
- [ ] FCM receives message + handles tap (documented test path).
- [ ] Crashlytics/Analytics report events; verify via test events in debug.
- [ ] No secret committed; `google-services.json.example` + instructions present.

### Phase 4 — Quality & Release (Done =)
- [ ] Full unit + instrumented suite green in CI.
- [ ] Release build: minify, shrink, R8 rules verified (no crashes on smoke run).
- [ ] `bundleRelease` produces AAB; mapping uploaded.
- [ ] Supported locales only (en, vi) via `resConfigs`.
- [ ] Signing via `keystore.properties`; release signed correctly.
- [ ] README documents clone → rename → configure → release steps end-to-end.

## §10 Task Handoff Workflow (for other people/AIs)

When you receive a task against this repo:

1. **Read this spec fully first** — it is the single source of truth. Do not ask questions already answered here.
2. Read `docs/PROJECT_STATUS.md` for the current phase/state.
3. Break the task into sub-tasks following TDD: write failing test → implement → green.
4. Follow conventions: module boundaries (§3), package structure (§4), English code/comments, pinned versions (§2), test levels (§8).
5. Run verification commands from §8.4 before considering work done.
6. Update `docs/PROJECT_STATUS.md` and this spec's §9 checklist when completing items.
7. Never commit secrets (§7.5).

**When starting a brand-new app from this base**: copy the repo → change root project name → change `applicationId`/namespace to the new app's → change app name/icon/colors → set API base URL + keys → add business features inside `feature:*` modules → release per §7.
