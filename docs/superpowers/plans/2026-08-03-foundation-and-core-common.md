# Foundation & core:common Implementation Plan

> **Lưu ý 2026-08-04**: plan này đã thực thi và merge (giữ nguyên làm tài liệu lịch sử). Spec gốc nó tham chiếu (`2026-08-03-android-base-architecture-design.md`) đã bị xoá, thay bằng spec v2 `docs/superpowers/specs/2026-08-04-base-app-architecture-design.md` (§2 kế thừa `:core:common`/`:core:testing` nguyên trạng).

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Convert `WzAndroidBase` from a single-module wizard skeleton into a Kotlin multi-module project with a `build-logic` convention-plugin setup, and stand up the `:core:common` and `:core:testing` modules containing the foundational, fully unit-tested contracts (`UiState`, `AppError`, `UiEvent`/`BaseViewModel`, `Navigator`/`NavTarget`, `DispatcherProvider`, `Logger`) that every later module in the spec depends on.

**Architecture:** Follows `docs/superpowers/specs/2026-08-03-android-base-architecture-design.md` §4–§5 (module structure, package convention) and §9/§8/§14 (state, navigation, common utility contracts). A `build-logic` included build provides a `wzbase.android.library` precompiled-script convention plugin so every Android library module gets identical `compileSdk`/`minSdk`/Java-17/testOptions configuration without repeating it. `:core:common` is a **no-Compose, Hilt-free** Android library — DI wiring (Hilt) and any Android-View-touching extension functions are deliberately out of scope for this plan (see "Not covered by this plan" at the end).

**Tech Stack:** Kotlin (compiled via AGP's built-in Kotlin support — no separate `org.jetbrains.kotlin.android` plugin id is applied anywhere in this repo's sibling projects, e.g. `/home/nam/projects/m82-iptv3/app/build.gradle.kts` and `/home/nam/projects/adflow-android`, confirming AGP 9.2.1 compiles `.kt` sources without it), AGP 9.2.1, Gradle 9.4.1 (already the wrapper version), JUnit4, kotlinx-coroutines-test, Turbine, androidx.lifecycle ViewModel.

## Global Constraints

- **AGP**: `9.2.1` (already declared in `gradle/libs.versions.toml` as `agp`) — do not change.
- **Gradle wrapper**: `9.4.1` (already the case — do not touch `gradle/wrapper/gradle-wrapper.properties`).
- **No separate Kotlin Gradle plugin id.** Do not add `org.jetbrains.kotlin.android` anywhere. AGP 9.2.1 compiles Kotlin sources natively; the `kotlin { compilerOptions { ... } }` extension is available on any module where `com.android.library`/`com.android.application` is applied, exactly as used in `/home/nam/projects/m82-iptv3/app/build.gradle.kts:89-93`.
- **compileSdk = 37, minSdk = 24** for every new module created in this plan (matches the most current sibling projects on this machine — `m82-iptv3`, `adflow-android` — both also on AGP 9.2.1). Note: the existing `app/build.gradle.kts` currently pins `compileSdk` to 36 via the newer block DSL (`release(36) { minorApiLevel = 1 }`) — this plan does **not** touch `app/build.gradle.kts`; reconciling `:app`'s compileSdk to 37 happens in the later plan that wires `:app` to the new core modules.
- **`targetSdk` does not apply to library modules.** Under AGP 9's `com.android.build.api.dsl` DSL, `targetSdk` only exists on `ApplicationBaseFlavor`/`TestBaseFlavor` (`LibraryBaseFlavor` has no such property) — confirmed during Task 1's final review. Every module `:core:common`/`:core:testing` create is a library module, so this constraint is structurally not applicable to them; do not try to satisfy it. It remains relevant only for `:app` (already at `targetSdk = 37`, see the pre-flight fix below).
- **Java/Kotlin source & target compatibility: 17** for every new module (matches `m82-iptv3`, which currently builds successfully on this same toolchain; `WzAndroidBase`'s current `app/build.gradle.kts` still says Java 11 — reconciling `:app` is out of scope here).
- **Namespace root for library modules**: `com.wavez.base.<module>` (spec §5). `:core:common` → `com.wavez.base.common`, `:core:testing` → `com.wavez.base.testing`.
- **No Hilt, no Compose, no KSP in this plan.** Those are introduced in later plans (DI wiring plan, Compose designsystem plan) once there's something concrete to inject/compose.
- **Dependency versions used in this plan** (verified against Maven Central / Google's Maven repo `maven-metadata.xml` on 2026-08-03 — use these exact versions, do not substitute):
  - `androidx.lifecycle:lifecycle-viewmodel-ktx` → `2.11.0`
  - `org.jetbrains.kotlinx:kotlinx-coroutines-core` → `1.11.0`
  - `org.jetbrains.kotlinx:kotlinx-coroutines-test` → `1.11.0`
  - `app.cash.turbine:turbine` → `1.2.1`
  - `junit:junit` → `4.13.2` (already in the catalog, unchanged)
- Every new Kotlin file must have a package declaration matching its directory (`com.wavez.base.common` under `core/common/src/{main,test}/java/com/wavez/base/common/`, `com.wavez.base.testing` under `core/testing/src/{main,test}/java/com/wavez/base/testing/`).
- `NavTarget` and `UiEvent` are **open marker interfaces** (`interface`, not `sealed interface`) — Kotlin `sealed` hierarchies can only be subclassed within the same compilation module, but `NavTarget`/`UiEvent` subtypes must be declared by consumer feature/app modules outside `:core:common` in later plans. This is a deliberate, necessary deviation from the illustrative `sealed interface NavTarget` snippet shown in the design spec's §8 (that snippet was signature-only, not meant to be copied verbatim). `UiState` and `AppError`, by contrast, are fully owned and closed within `:core:common`, so they stay `sealed interface`.

---

## Not covered by this plan (explicitly deferred to later plans)

This plan implements only the "Foundation" slice. Per the design spec's module table (§4), the remaining modules — `:core:network`, `:core:database`, `:core:datastore`, `:core:ui`, `:core:designsystem`, `:ads`, `:ads-compose`, `:billing`, and the `:app` composition root — each need their own implementation plan, built on top of what this plan produces. `PermissionManager`, the `View.visible()/gone()`-style extension functions, and `PremiumGate` (§7/§14) also belong in `:core:common` per the spec, but are deferred to a follow-up "core:common extensions" plan to keep this plan's scope to the state/event/navigation/dispatcher/logging contracts only.

---

### Task 1: `build-logic` convention plugin + `:core:common` module skeleton

**Files:**
- Create: `build-logic/settings.gradle.kts`
- Create: `build-logic/convention/build.gradle.kts`
- Create: `build-logic/convention/src/main/kotlin/WzBaseAndroidLibraryConventionPlugin.kt`
- Modify: `settings.gradle.kts` (root)
- Create: `core/common/build.gradle.kts`

**Interfaces:**
- Produces: Gradle plugin id `wzbase.android.library`, applicable from any module via `plugins { id("wzbase.android.library") }`, configuring `compileSdk = 37`, `minSdk = 24`, Java/Kotlin 17, and `testOptions.unitTests.isReturnDefaultValues = true`.
- Produces: Gradle module `:core:common`, namespace `com.wavez.base.common`, empty (no Kotlin sources yet — added in Tasks 2–5).

- [ ] **Step 1: Create the `build-logic` included build's settings file**

Create `build-logic/settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "build-logic"
include(":convention")
```

- [ ] **Step 2: Create the `convention` module's build file**

Create `build-logic/convention/build.gradle.kts`:

```kotlin
plugins {
    `kotlin-dsl`
}

group = "com.wavez.base.buildlogic"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

dependencies {
    compileOnly("com.android.tools.build:gradle:9.2.1")
}

gradlePlugin {
    plugins {
        register("androidLibrary") {
            id = "wzbase.android.library"
            implementationClass = "WzBaseAndroidLibraryConventionPlugin"
        }
    }
}
```

- [ ] **Step 3: Write the convention plugin class**

Create `build-logic/convention/src/main/kotlin/WzBaseAndroidLibraryConventionPlugin.kt`:

```kotlin
import com.android.build.gradle.LibraryExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class WzBaseAndroidLibraryConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                compileSdk = 37

                defaultConfig {
                    minSdk = 24
                }

                compileOptions {
                    sourceCompatibility = JavaVersion.VERSION_17
                    targetCompatibility = JavaVersion.VERSION_17
                }

                testOptions {
                    unitTests.isReturnDefaultValues = true
                }
            }

            extensions.configure<KotlinAndroidProjectExtension> {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_17)
                }
            }
        }
    }
}
```

- [ ] **Step 4: Wire the included build and the new module into the root settings**

Modify `settings.gradle.kts`. Add `includeBuild("build-logic")` as the first line inside the existing `pluginManagement { }` block, and add `include(":core:common")` after `include(":app")`:

```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "WzAndroidBase"
include(":app")
include(":core:common")
```

- [ ] **Step 5: Create the `:core:common` module build file**

Create `core/common/build.gradle.kts`:

```kotlin
plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.common"
}
```

- [ ] **Step 6: Verify the module builds**

Run: `./gradlew :core:common:build`
Expected: `BUILD SUCCESSFUL` (the module has no source files yet — an empty library module building successfully confirms the convention plugin and Gradle wiring are correct).

- [ ] **Step 7: Commit**

```bash
git add build-logic settings.gradle.kts core/common/build.gradle.kts
git commit -m "Add build-logic convention plugin and scaffold :core:common"
```

---

### Task 2: `UiState<T>` + `AppError`

**Files:**
- Create: `core/common/src/main/java/com/wavez/base/common/UiState.kt`
- Create: `core/common/src/main/java/com/wavez/base/common/AppError.kt`
- Test: `core/common/src/test/java/com/wavez/base/common/UiStateTest.kt`
- Modify: `core/common/build.gradle.kts`

**Interfaces:**
- Produces: `sealed interface UiState<out T>` with `Loading`, `Success<T>(data: T)`, `Error(error: AppError)`; extension `fun <T> UiState<T>.dataOrNull(): T?`.
- Produces: `sealed interface AppError` with `Network(cause: Throwable)`, `Http(code: Int)`, `Unknown(cause: Throwable?)`, `Validation(message: String)`.

- [ ] **Step 1: Add JUnit test dependency**

Modify `core/common/build.gradle.kts` — add a `dependencies` block:

```kotlin
plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.common"
}

dependencies {
    testImplementation(libs.junit)
}
```

- [ ] **Step 2: Write the failing test**

Create `core/common/src/test/java/com/wavez/base/common/UiStateTest.kt`:

```kotlin
package com.wavez.base.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiStateTest {

    @Test
    fun `dataOrNull returns data when Success`() {
        val state: UiState<Int> = UiState.Success(42)
        assertEquals(42, state.dataOrNull())
    }

    @Test
    fun `dataOrNull returns null when Loading`() {
        val state: UiState<Int> = UiState.Loading
        assertNull(state.dataOrNull())
    }

    @Test
    fun `dataOrNull returns null when Error`() {
        val state: UiState<Int> = UiState.Error(AppError.Unknown(null))
        assertNull(state.dataOrNull())
    }
}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.UiStateTest"`
Expected: FAIL — compilation error, `UiState`/`AppError` are unresolved references.

- [ ] **Step 4: Implement `AppError`**

Create `core/common/src/main/java/com/wavez/base/common/AppError.kt`:

```kotlin
package com.wavez.base.common

sealed interface AppError {
    data class Network(val cause: Throwable) : AppError
    data class Http(val code: Int) : AppError
    data class Unknown(val cause: Throwable?) : AppError
    data class Validation(val message: String) : AppError
}
```

- [ ] **Step 5: Implement `UiState`**

Create `core/common/src/main/java/com/wavez/base/common/UiState.kt`:

```kotlin
package com.wavez.base.common

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val error: AppError) : UiState<Nothing>
}

fun <T> UiState<T>.dataOrNull(): T? = (this as? UiState.Success)?.data
```

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.UiStateTest"`
Expected: PASS (3 tests).

- [ ] **Step 7: Commit**

```bash
git add core/common/build.gradle.kts core/common/src/main/java/com/wavez/base/common/UiState.kt core/common/src/main/java/com/wavez/base/common/AppError.kt core/common/src/test/java/com/wavez/base/common/UiStateTest.kt
git commit -m "Add UiState and AppError to core:common"
```

---

### Task 3: `UiEvent` + `BaseViewModel`

**Files:**
- Create: `core/common/src/main/java/com/wavez/base/common/UiEvent.kt`
- Create: `core/common/src/main/java/com/wavez/base/common/BaseViewModel.kt`
- Test: `core/common/src/test/java/com/wavez/base/common/BaseViewModelTest.kt`
- Modify: `core/common/build.gradle.kts`

**Interfaces:**
- Consumes: (none from earlier tasks)
- Produces: `interface UiEvent` (open marker, subclassed by feature/app modules later). `abstract class BaseViewModel : ViewModel()` exposing `val events: Flow<UiEvent>` and `protected fun sendEvent(event: UiEvent)`.

- [ ] **Step 1: Add dependencies**

Modify `core/common/build.gradle.kts`:

```kotlin
plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.common"
}

dependencies {
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
```

Modify `gradle/libs.versions.toml` — add to `[versions]`:

```toml
lifecycleViewmodelKtx = "2.11.0"
kotlinxCoroutines = "1.11.0"
turbine = "1.2.1"
```

add to `[libraries]`:

```toml
androidx-lifecycle-viewmodel-ktx = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-ktx", version.ref = "lifecycleViewmodelKtx" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutines" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutines" }
turbine = { group = "app.cash.turbine", name = "turbine", version.ref = "turbine" }
```

- [ ] **Step 2: Write the failing test**

Create `core/common/src/test/java/com/wavez/base/common/BaseViewModelTest.kt`:

```kotlin
package com.wavez.base.common

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private data class TestEvent(val payload: String) : UiEvent

private class TestViewModel : BaseViewModel() {
    fun trigger(payload: String) = sendEvent(TestEvent(payload))
}

@OptIn(ExperimentalCoroutinesApi::class)
class BaseViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendEvent emits on events flow`() = runTest {
        val viewModel = TestViewModel()

        viewModel.events.test {
            viewModel.trigger("hello")
            assertEquals(TestEvent("hello"), awaitItem())
        }
    }
}
```

- [ ] **Step 3: Run the test to verify it fails**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.BaseViewModelTest"`
Expected: FAIL — `UiEvent`/`BaseViewModel` unresolved references.

- [ ] **Step 4: Implement `UiEvent`**

Create `core/common/src/main/java/com/wavez/base/common/UiEvent.kt`:

```kotlin
package com.wavez.base.common

interface UiEvent
```

- [ ] **Step 5: Implement `BaseViewModel`**

Create `core/common/src/main/java/com/wavez/base/common/BaseViewModel.kt`:

```kotlin
package com.wavez.base.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

abstract class BaseViewModel : ViewModel() {

    private val eventChannel = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = eventChannel.receiveAsFlow()

    protected fun sendEvent(event: UiEvent) {
        viewModelScope.launch {
            eventChannel.send(event)
        }
    }
}
```

- [ ] **Step 6: Run the test to verify it passes**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.BaseViewModelTest"`
Expected: PASS (1 test).

- [ ] **Step 7: Commit**

```bash
git add gradle/libs.versions.toml core/common/build.gradle.kts core/common/src/main/java/com/wavez/base/common/UiEvent.kt core/common/src/main/java/com/wavez/base/common/BaseViewModel.kt core/common/src/test/java/com/wavez/base/common/BaseViewModelTest.kt
git commit -m "Add UiEvent and BaseViewModel to core:common"
```

---

### Task 4: `DispatcherProvider`

**Files:**
- Create: `core/common/src/main/java/com/wavez/base/common/DispatcherProvider.kt`
- Test: `core/common/src/test/java/com/wavez/base/common/DefaultDispatcherProviderTest.kt`

**Interfaces:**
- Consumes: (none)
- Produces: `interface DispatcherProvider { val main: CoroutineDispatcher; val io: CoroutineDispatcher; val default: CoroutineDispatcher }` and `class DefaultDispatcherProvider : DispatcherProvider`.

- [ ] **Step 1: Write the failing test**

Create `core/common/src/test/java/com/wavez/base/common/DefaultDispatcherProviderTest.kt`:

```kotlin
package com.wavez.base.common

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultDispatcherProviderTest {

    private val provider = DefaultDispatcherProvider()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `io returns Dispatchers IO`() {
        assertSame(Dispatchers.IO, provider.io)
    }

    @Test
    fun `default returns Dispatchers Default`() {
        assertSame(Dispatchers.Default, provider.default)
    }

    @Test
    fun `main returns the dispatcher installed via Dispatchers setMain`() {
        assertSame(Dispatchers.Main, provider.main)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.DefaultDispatcherProviderTest"`
Expected: FAIL — `DispatcherProvider`/`DefaultDispatcherProvider` unresolved references.

- [ ] **Step 3: Implement `DispatcherProvider`**

Create `core/common/src/main/java/com/wavez/base/common/DispatcherProvider.kt`:

```kotlin
package com.wavez.base.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

interface DispatcherProvider {
    val main: CoroutineDispatcher
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
}

class DefaultDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher get() = Dispatchers.Main
    override val io: CoroutineDispatcher get() = Dispatchers.IO
    override val default: CoroutineDispatcher get() = Dispatchers.Default
}
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.DefaultDispatcherProviderTest"`
Expected: PASS (3 tests).

- [ ] **Step 5: Commit**

```bash
git add core/common/src/main/java/com/wavez/base/common/DispatcherProvider.kt core/common/src/test/java/com/wavez/base/common/DefaultDispatcherProviderTest.kt
git commit -m "Add DispatcherProvider to core:common"
```

---

### Task 5: `Logger` + `LogcatLogger`

**Files:**
- Create: `core/common/src/main/java/com/wavez/base/common/Logger.kt`
- Create: `core/common/src/main/java/com/wavez/base/common/LogcatLogger.kt`
- Test: `core/common/src/test/java/com/wavez/base/common/LogcatLoggerTest.kt`

**Interfaces:**
- Consumes: (none)
- Produces: `interface Logger { fun d(tag: String, message: String); fun w(tag: String, message: String); fun e(tag: String, message: String, throwable: Throwable? = null) }`. `open class LogcatLogger(debugEnabled: Boolean) : Logger` with an `internal open fun writeLog(level: Level, tag: String, message: String, throwable: Throwable?)` seam that subclasses (tests) can override to avoid calling the real `android.util.Log`.

- [ ] **Step 1: Write the failing test**

Create `core/common/src/test/java/com/wavez/base/common/LogcatLoggerTest.kt`:

```kotlin
package com.wavez.base.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class RecordingLogcatLogger(debugEnabled: Boolean) : LogcatLogger(debugEnabled) {
    val records = mutableListOf<String>()

    override fun writeLog(level: Level, tag: String, message: String, throwable: Throwable?) {
        records += "$level:$tag:$message"
    }
}

class LogcatLoggerTest {

    @Test
    fun `logs when debug enabled`() {
        val logger = RecordingLogcatLogger(debugEnabled = true)

        logger.d("Tag", "hello")

        assertEquals(listOf("DEBUG:Tag:hello"), logger.records)
    }

    @Test
    fun `does not log when debug disabled`() {
        val logger = RecordingLogcatLogger(debugEnabled = false)

        logger.d("Tag", "hello")

        assertTrue(logger.records.isEmpty())
    }

    @Test
    fun `error includes ERROR level`() {
        val logger = RecordingLogcatLogger(debugEnabled = true)

        logger.e("Tag", "boom", null)

        assertEquals(listOf("ERROR:Tag:boom"), logger.records)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.LogcatLoggerTest"`
Expected: FAIL — `Logger`/`LogcatLogger` unresolved references.

- [ ] **Step 3: Implement `Logger`**

Create `core/common/src/main/java/com/wavez/base/common/Logger.kt`:

```kotlin
package com.wavez.base.common

interface Logger {
    fun d(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}
```

- [ ] **Step 4: Implement `LogcatLogger`**

Create `core/common/src/main/java/com/wavez/base/common/LogcatLogger.kt`:

```kotlin
package com.wavez.base.common

import android.util.Log

open class LogcatLogger(private val debugEnabled: Boolean) : Logger {

    internal enum class Level { DEBUG, WARN, ERROR }

    override fun d(tag: String, message: String) {
        if (debugEnabled) writeLog(Level.DEBUG, tag, message, null)
    }

    override fun w(tag: String, message: String) {
        if (debugEnabled) writeLog(Level.WARN, tag, message, null)
    }

    override fun e(tag: String, message: String, throwable: Throwable?) {
        if (debugEnabled) writeLog(Level.ERROR, tag, message, throwable)
    }

    internal open fun writeLog(level: Level, tag: String, message: String, throwable: Throwable?) {
        when (level) {
            Level.DEBUG -> Log.d(tag, message)
            Level.WARN -> Log.w(tag, message)
            Level.ERROR -> Log.e(tag, message, throwable)
        }
    }
}
```

- [ ] **Step 5: Run the test to verify it passes**

Run: `./gradlew :core:common:testDebugUnitTest --tests "com.wavez.base.common.LogcatLoggerTest"`
Expected: PASS (3 tests).

- [ ] **Step 6: Commit**

```bash
git add core/common/src/main/java/com/wavez/base/common/Logger.kt core/common/src/main/java/com/wavez/base/common/LogcatLogger.kt core/common/src/test/java/com/wavez/base/common/LogcatLoggerTest.kt
git commit -m "Add Logger and LogcatLogger to core:common"
```

---

### Task 6: `Navigator`/`NavTarget` + `:core:testing` module with `FakeNavigator`

**Files:**
- Create: `core/common/src/main/java/com/wavez/base/common/Navigator.kt`
- Create: `core/testing/build.gradle.kts`
- Create: `core/testing/src/main/java/com/wavez/base/testing/FakeNavigator.kt`
- Test: `core/testing/src/test/java/com/wavez/base/testing/FakeNavigatorTest.kt`
- Modify: `settings.gradle.kts` (root)

**Interfaces:**
- Consumes: (none)
- Produces: `interface NavTarget` (open marker), `interface Navigator { fun navigate(target: NavTarget); fun back() }` in `:core:common`. `class FakeNavigator : Navigator` in `:core:testing`, exposing `val navigatedTargets: List<NavTarget>` and `val backCallCount: Int`.

- [ ] **Step 1: Implement `Navigator`/`NavTarget` in `:core:common`**

Create `core/common/src/main/java/com/wavez/base/common/Navigator.kt`:

```kotlin
package com.wavez.base.common

interface NavTarget

interface Navigator {
    fun navigate(target: NavTarget)
    fun back()
}
```

- [ ] **Step 2: Wire the `:core:testing` module into the build**

Modify `settings.gradle.kts` — add after `include(":core:common")`:

```kotlin
include(":core:testing")
```

- [ ] **Step 3: Create the `:core:testing` module build file**

Create `core/testing/build.gradle.kts`:

```kotlin
plugins {
    id("wzbase.android.library")
}

android {
    namespace = "com.wavez.base.testing"
}

dependencies {
    api(project(":core:common"))

    testImplementation(libs.junit)
}
```

- [ ] **Step 4: Write the failing test**

Create `core/testing/src/test/java/com/wavez/base/testing/FakeNavigatorTest.kt`:

```kotlin
package com.wavez.base.testing

import com.wavez.base.common.NavTarget
import org.junit.Assert.assertEquals
import org.junit.Test

private data class TestTarget(val route: String) : NavTarget

class FakeNavigatorTest {

    @Test
    fun `navigate records targets in order`() {
        val navigator = FakeNavigator()

        navigator.navigate(TestTarget("home"))
        navigator.navigate(TestTarget("detail"))

        assertEquals(listOf(TestTarget("home"), TestTarget("detail")), navigator.navigatedTargets)
    }

    @Test
    fun `back increments call count`() {
        val navigator = FakeNavigator()

        navigator.back()
        navigator.back()

        assertEquals(2, navigator.backCallCount)
    }
}
```

- [ ] **Step 5: Run the test to verify it fails**

Run: `./gradlew :core:testing:testDebugUnitTest --tests "com.wavez.base.testing.FakeNavigatorTest"`
Expected: FAIL — `FakeNavigator` unresolved reference (module doesn't compile yet).

- [ ] **Step 6: Implement `FakeNavigator`**

Create `core/testing/src/main/java/com/wavez/base/testing/FakeNavigator.kt`:

```kotlin
package com.wavez.base.testing

import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator

class FakeNavigator : Navigator {

    private val _navigatedTargets = mutableListOf<NavTarget>()
    val navigatedTargets: List<NavTarget> get() = _navigatedTargets

    var backCallCount: Int = 0
        private set

    override fun navigate(target: NavTarget) {
        _navigatedTargets += target
    }

    override fun back() {
        backCallCount += 1
    }
}
```

- [ ] **Step 7: Run the test to verify it passes**

Run: `./gradlew :core:testing:testDebugUnitTest --tests "com.wavez.base.testing.FakeNavigatorTest"`
Expected: PASS (2 tests).

- [ ] **Step 8: Commit**

```bash
git add settings.gradle.kts core/common/src/main/java/com/wavez/base/common/Navigator.kt core/testing/build.gradle.kts core/testing/src/main/java/com/wavez/base/testing/FakeNavigator.kt core/testing/src/test/java/com/wavez/base/testing/FakeNavigatorTest.kt
git commit -m "Add Navigator/NavTarget to core:common and FakeNavigator to core:testing"
```

---

### Task 7: Full project verification

**Files:** (none — verification only)

- [ ] **Step 1: Run the full test suite for both new modules**

Run: `./gradlew :core:common:testDebugUnitTest :core:testing:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, all 12 tests across `UiStateTest` (3), `BaseViewModelTest` (1), `DefaultDispatcherProviderTest` (3), `LogcatLoggerTest` (3), `FakeNavigatorTest` (2) pass.

- [ ] **Step 2: Run a full project build**

Run: `./gradlew build`
Expected: `BUILD SUCCESSFUL` — confirms `:app` (untouched), `:core:common`, and `:core:testing` all build together with no cross-module conflicts.

- [ ] **Step 3: Commit if the above steps required any fixes**

If Steps 1–2 required any code changes to pass, stage and commit them now with a message describing the fix. If no changes were needed, skip this step.

---

## Self-Review Notes

- **Spec coverage**: this plan covers design-spec §4 (module scaffolding for `:core:common`/`:core:testing` only), §5 (namespace convention), §8 (Navigator/NavTarget, with the sealed→open-interface correction noted in Global Constraints), §9 (`UiState`, `AppError`, `UiEvent`, `BaseViewModel`), and the `Logger`/`DispatcherProvider` portions of §14. It intentionally does **not** cover `PermissionManager`, extension functions, `PremiumGate`, or any other module (§6, §7, §10–§13) — see "Not covered by this plan" above; those need their own plans.
- **Type consistency checked**: `UiEvent` (Task 3) is the same type `NavTarget`-adjacent navigation events will implement later; `Navigator`/`NavTarget` (Task 6) match the signatures used in the design spec's §7/§8/§12 illustrations, modulo the sealed→open fix. `DispatcherProvider`/`Logger` (Tasks 4–5) have no dependents within this plan, so no cross-task signature drift is possible yet.
