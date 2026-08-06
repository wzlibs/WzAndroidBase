# DeepSeek Task: Refactor Android Package Structure

## Context

Current source packages under `com.wz.base` are mixed between app features, UI base classes,
data/local infrastructure, network, ads, billing, remote config, and DI. This makes the project
harder to scan and assign ownership for future feature work.

Refactor the package layout only. Keep runtime behavior unchanged.

## Goal

Move classes into a clearer package structure grouped by responsibility:

```text
com.wz.base
├── app
├── core
│   ├── ads
│   ├── analytics
│   ├── billing
│   ├── common
│   ├── data
│   │   └── local
│   ├── network
│   ├── remoteconfig
│   ├── ui
│   └── update
├── di
└── feature
    ├── home
    ├── language
    ├── onboarding
    ├── settings
    └── splash
```

Do not change `namespace` or `applicationId`; both must remain `com.wz.base`.

## Target Mapping

Move app bootstrap code:

- `com.wz.base.WzBaseApplication` -> `com.wz.base.app.WzBaseApplication`

Move shared/core packages:

- `com.wz.base.common.*` -> `com.wz.base.core.common.*`
- `com.wz.base.ui.*` -> `com.wz.base.core.ui.*`
- `com.wz.base.network.*` -> `com.wz.base.core.network.*`
- `com.wz.base.network.di.*` -> `com.wz.base.core.network.di.*`
- `com.wz.base.analytics.*` -> `com.wz.base.core.analytics.*`
- `com.wz.base.analytics.di.*` -> `com.wz.base.core.analytics.di.*`
- `com.wz.base.billing.*` -> `com.wz.base.core.billing.*`
- `com.wz.base.billing.di.*` -> `com.wz.base.core.billing.di.*`
- `com.wz.base.ads.*` -> `com.wz.base.core.ads.*`
- `com.wz.base.ads.di.*` -> `com.wz.base.core.ads.di.*`
- `com.wz.base.remoteconfig.*` -> `com.wz.base.core.remoteconfig.*`
- `com.wz.base.remoteconfig.di.*` -> `com.wz.base.core.remoteconfig.di.*`
- `com.wz.base.update.*` -> `com.wz.base.core.update.*`
- `com.wz.base.update.di.*` -> `com.wz.base.core.update.di.*`

Move local persistence packages:

- `com.wz.base.datastore.*` -> `com.wz.base.core.data.local.datastore.*`
- `com.wz.base.datastore.di.*` -> `com.wz.base.core.data.local.datastore.di.*`
- `com.wz.base.database.*` -> `com.wz.base.core.data.local.database.*`
- `com.wz.base.database.di.*` -> `com.wz.base.core.data.local.database.di.*`

Move features:

- `com.wz.base.language.*` -> `com.wz.base.feature.language.*`
- Keep existing `com.wz.base.feature.home.*`
- Keep existing `com.wz.base.feature.onboarding.*`
- Keep existing `com.wz.base.feature.settings.*`
- Keep existing `com.wz.base.feature.splash.*`

Keep app-level DI:

- Keep `com.wz.base.di.*` as app-level bindings only.
- Update imports inside app-level DI to reference the new `core.*` packages.

## Implementation Requirements

- Move the matching files under `app/src/main/java` so filesystem paths match package names.
- Move/update matching files under `app/src/test/java` so tests use the same package structure.
- Update every Kotlin `package` declaration and import impacted by the move.
- Update `app/src/main/AndroidManifest.xml`:
  - `android:name=".app.WzBaseApplication"`
  - language activity path becomes `.feature.language.LanguageSelectionActivity`
  - existing feature activity paths must still resolve after import/package updates.
- Keep generated binding/resource imports as `com.wz.base.R` and `com.wz.base.databinding.*`.
- Preserve Hilt annotations and module install scopes exactly as they are.
- Preserve Remote Config, AdFlow, billing, settings, splash, onboarding, home, and language behavior.
- Do not rename classes, resources, layouts, string keys, Gradle modules, product flavors, or build variants.
- Do not introduce new abstractions in this task.

## Acceptance Criteria

- `rg '^package ' app/src/main/java app/src/test/java` shows no direct top-level packages under
  `com.wz.base` for `ads`, `analytics`, `billing`, `common`, `database`, `datastore`, `language`,
  `network`, `remoteconfig`, `ui`, or `update`.
- `AndroidManifest.xml` points to the new application and activity package names.
- All imports compile after the move.
- Existing tests compile after package updates.
- Runtime behavior is unchanged.

## Verification

Run these checks after the refactor:

```bash
flutter test
flutter analyze
/bin/bash -lc "ANDROID_HOME=/home/nam/Android/Sdk ./gradlew :app:assembleDebug --stacktrace"
```

Also run Android unit tests if available:

```bash
./gradlew testDebugUnitTest
```

Use these static checks to catch missed package references:

```bash
rg 'com\.wz\.base\.(ads|analytics|billing|common|database|datastore|language|network|remoteconfig|ui|update)' app/src/main/java app/src/test/java app/src/main/AndroidManifest.xml
rg '^package com\.wz\.base\.(ads|analytics|billing|common|database|datastore|language|network|remoteconfig|ui|update)' app/src/main/java app/src/test/java
```

## Notes

- This is a package/layout refactor only. If a file appears to need behavior changes to compile,
  prefer the smallest import/package fix and call out the issue separately.
- Keep git history readable by using file moves where possible.
