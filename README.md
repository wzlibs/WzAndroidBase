# WzBaseProject

Android Native Base Project — MVVM + Clean Architecture, XML + ViewBinding, multi-module.
Reusable foundation for the company's Android apps: clone → change app identity → ship.

> **Single source of truth: `docs/BASE_PROJECT_SPEC.md`.** Read it before starting any work.

## Tech stack

| Component | Version |
|---|---|
| Kotlin | 2.3.20 |
| AGP | 9.2.1 |
| Gradle | 9.4.1 |
| JDK | 21 |
| minSdk / target / compile | 24 / 37 / 37 |
| DI | Hilt 2.60.1 |
| Network | Retrofit 3.0.0, OkHttp 5.4.0, kotlinx.serialization |
| Persistence | Room 2.7.2, DataStore 1.2.1, Security-Crypto |
| Ads (internal) | [adflow](https://github.com/wzlibs/adflow) `v1.0.0-alpha05` (JitPack) |
| Billing (internal) | [billing_library](https://github.com/wzlibs/billing_library) `v1.0.0` (JitPack) |

## Modules

```
:app
 └── feature:splash, :feature:onboarding, :feature:auth, :feature:home, :feature:settings
        └── core:common, :core:designsystem, :core:ui, :core:network,
            :core:datastore, :core:database, :core:ads, :core:billing
```

## Build & verify

```
./gradlew assembleDebug        # build APK
./gradlew testDebugUnitTest    # unit tests
./gradlew lintDebug            # Android lint
./gradlew ktlintCheck detekt   # style + static analysis
./gradlew check                # everything above
```

## Third-party seams (default-first)

Analytics, Remote Config, Update checker, Ads (adflow), Billing (billing_library) ship as
**seams** (interfaces + NoOp defaults) so the base runs standalone. To enable a real provider
(e.g. Firebase), add the SDK and bind it via Hilt — see spec §6.

### Firebase (Analytics / Crashlytics / FCM / Remote Config)

1. Create a Firebase project at https://console.firebase.google.com and register the app.
2. Download `google-services.json` and place it in `app/` (git-ignored). A template is at
   `google-services.json.example`.
3. Add the Google Services plugin + Firebase dependencies in `:app` (and bind real impls for the
   seams you want).
4. Never commit `google-services.json`.

## Start a new app from this base

1. Copy this repo (or fork).
2. Change `rootProject.name` in `settings.gradle.kts`, `namespace`/`applicationId` in `app/build.gradle.kts`.
3. Change app name / icon / colors (resources in `core:designsystem` + `app`).
4. Set API base URL + keys (see §7.5 of the spec).
5. Add business features in `feature:*` modules.
6. Release per spec §7 (signing, R8, AAB).
