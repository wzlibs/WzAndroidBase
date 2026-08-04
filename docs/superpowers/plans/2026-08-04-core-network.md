# core:network Implementation Plan

> **⚠️ SUPERSEDED (2026-08-04)** — File này mô tả kế hoạch `:core:network` viết cho **worktree đã bị bỏ** của phiên trước (5 commit, đã `discard_changes` khi dọn worktree). Bản `:core:network` **thực tế trên `master` là một implementation độc lập khác** (do phiên song song viết), có thêm Hilt wiring mà bản trong plan này cố tình chưa làm. File này **không mô tả đúng code hiện tại** — chỉ giữ làm tài liệu tham khảo lịch sử. Spec gốc (`2026-08-03-...`) cũng đã bị xoá, thay bằng spec v2 `docs/superpowers/specs/2026-08-04-base-app-architecture-design.md`.

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Stand up the `:core:network` module per the design spec's §11 (Networking base): a Retrofit + OkHttp + kotlinx.serialization stack, a centralized `safeApiCall` that maps exceptions to `:core:common`'s `AppError`, an auth-interceptor seam (`TokenProvider`/`AuthInterceptor`), and an application-scoped `NetworkMonitor` (generalizing the reference project's per-Activity `NetworkTracker`).

**Architecture:** Follows `docs/superpowers/specs/2026-08-03-android-base-architecture-design.md` §11. `:core:network` is a plain Android library (via the existing `wzbase.android.library` convention plugin from the Foundation plan — no changes needed to that plugin) depending only on `:core:common`. **No Hilt yet** — this plan produces plain constructor-injectable classes and top-level factory functions; Hilt bindings are introduced in a dedicated later "DI wiring" plan once several core modules exist to wire together at once (same deferral rationale as the Foundation plan).

**Tech Stack:** Retrofit 3.0.0, OkHttp 5.4.0, kotlinx.serialization 1.11.0 (`org.jetbrains.kotlin.plugin.serialization` compiler plugin), `retrofit2:converter-kotlinx-serialization` 3.0.0, `androidx.lifecycle:lifecycle-process` 2.11.0, `okhttp3:mockwebserver` 5.4.0 (test-only).

## Global Constraints

- **compileSdk = 37, minSdk = 24, Java/Kotlin 17** — inherited automatically from the `wzbase.android.library` convention plugin (`build-logic/convention/src/main/kotlin/WzBaseAndroidLibraryConventionPlugin.kt`, already built and proven in the Foundation plan). Do **not** modify that plugin in this plan.
- **Namespace**: `com.wavez.base.network` for `:core:network`, matching the `com.wavez.base.<module>` convention.
- **No Hilt, no Compose, no KSP in this plan.** Plain Kotlin classes/functions only.
- **`:core:network` depends only on `:core:common`** (for `AppError`/`UiState`) — never on `:core:ui`/`:core:designsystem`/`:ads`/`:billing`, per the spec's module dependency rule.
- **Dependency versions used in this plan** (verified against Maven Central `maven-metadata.xml` on 2026-08-03 — use these exact versions, do not substitute):
  - `com.squareup.retrofit2:retrofit` → `3.0.0`
  - `com.squareup.retrofit2:converter-kotlinx-serialization` → `3.0.0`
  - `com.squareup.okhttp3:okhttp` → `5.4.0`
  - `com.squareup.okhttp3:logging-interceptor` → `5.4.0`
  - `com.squareup.okhttp3:mockwebserver` → `5.4.0` (test-only)
  - `org.jetbrains.kotlinx:kotlinx-serialization-json` → `1.11.0`
  - `androidx.lifecycle:lifecycle-process` → `2.11.0`
- **Kotlin serialization compiler plugin version is genuinely uncertain and must be empirically resolved, exactly like Task 1 of the Foundation plan resolved the `KotlinAndroidProjectExtension` uncertainty.** AGP 9.2.1's built-in Kotlin support was empirically found (Foundation plan, Task 1) to compile against `kotlin-gradle-plugin` `2.2.10` for the `:core:common`/`:core:testing` modules. Try applying `id("org.jetbrains.kotlin.plugin.serialization") version "2.2.10"` in `core/network/build.gradle.kts` first (add a `kotlin = "2.2.10"` version entry + `kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }` plugin alias to `gradle/libs.versions.toml`, matching the pattern `adflow-android`'s own `libs.versions.toml` uses for its `kotlin-compose` plugin alias). If the actual Kotlin compiler version compiling this module differs (visible in the build error if the plugin version doesn't match), adjust the `kotlin` version to match the real error output — this is pre-authorized latitude, not a deviation requiring escalation. Document whatever the real version turns out to be.
- **`safeApiCall` must rethrow `kotlinx.coroutines.CancellationException` instead of catching it** — swallowing cancellation breaks structured concurrency (a cancelled coroutine that gets converted to `UiState.Error` instead of propagating cancellation is a real correctness bug, not a style choice). The catch-block ordering in this plan's exact code already handles this; do not reorder or remove the `CancellationException` catch-and-rethrow.
- Every new Kotlin file must have package `com.wavez.base.network` matching its directory under `core/network/src/{main,test}/java/com/wavez/base/network/`.
- Follow the existing per-module `.gitignore` convention (`core/common/.gitignore`, `core/testing/.gitignore` each contain `/build`) — `core/network/.gitignore` needs the same, created in Task 1.

---

## Not covered by this plan

`:core:database`, `:core:datastore`, `:core:ui`, `:core:designsystem`, `:ads`/`:ads-compose`, `:billing`, `:app` composition, and Hilt DI wiring for `:core:network` — all deferred to their own plans per the spec's module table (§4).

---

### Task 1: `:core:network` module scaffold + dependencies

**Files:**
- Create: `core/network/build.gradle.kts`
- Create: `core/network/.gitignore`
- Modify: `settings.gradle.kts` (root)
- Modify: `gradle/libs.versions.toml`

**Interfaces:**
- Produces: empty Gradle module `:core:network`, namespace `com.wavez.base.network`, depending on `:core:common` via `api(project(":core:common"))` (same rationale as `:core:testing` in the Foundation plan: `AppError`/`UiState` types are re-exported through `:core:network`'s own public API in later tasks).

- [ ] **Step 1: Add dependency versions and libraries to the catalog**

Modify `gradle/libs.versions.toml`. Add to `[versions]` (after the existing `turbine = "1.2.1"` line):

```toml
kotlin = "2.2.10"
retrofit = "3.0.0"
okhttp = "5.4.0"
kotlinxSerializationJson = "1.11.0"
lifecycleProcess = "2.11.0"
```

Add to `[libraries]` (after the existing `turbine = ...` line):

```toml
retrofit-core = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-kotlinx-serialization = { group = "com.squareup.retrofit2", name = "converter-kotlinx-serialization", version.ref = "retrofit" }
okhttp-core = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
okhttp-mockwebserver = { group = "com.squareup.okhttp3", name = "mockwebserver", version.ref = "okhttp" }
kotlinx-serialization-json = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-json", version.ref = "kotlinxSerializationJson" }
androidx-lifecycle-process = { group = "androidx.lifecycle", name = "lifecycle-process", version.ref = "lifecycleProcess" }
```

Add a `[plugins]` entry (the file already has an `[plugins]` section with `android-application`; add after it):

```toml
kotlin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "kotlin" }
```

- [ ] **Step 2: Wire the module into the build**

Modify `settings.gradle.kts` — add after `include(":core:testing")`:

```kotlin
include(":core:network")
```

- [ ] **Step 3: Create the module build file**

Create `core/network/build.gradle.kts`:

```kotlin
plugins {
    id("wzbase.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.wavez.base.network"
}

dependencies {
    api(project(":core:common"))

    api(libs.retrofit.core)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    api(libs.okhttp.core)
    implementation(libs.okhttp.logging.interceptor)
    api(libs.kotlinx.serialization.json)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
}
```

- [ ] **Step 4: Create the module's `.gitignore`**

Create `core/network/.gitignore`:

```
/build
```

- [ ] **Step 5: Verify the module builds**

Run: `./gradlew :core:network:build`
Expected: `BUILD SUCCESSFUL`. If it fails specifically on the `kotlin-serialization` plugin version not matching the Kotlin compiler actually in use, read the exact error, adjust the `kotlin` version in `gradle/libs.versions.toml` to the version the error reports, and retry — document what the real version was and why in your report.

- [ ] **Step 6: Commit**

```bash
git add gradle/libs.versions.toml settings.gradle.kts core/network/build.gradle.kts core/network/.gitignore
git commit -m "Scaffold :core:network module with Retrofit/OkHttp/kotlinx.serialization deps"
```

---

### Task 2: `safeApiCall`

**Files:**
- Create: `core/network/src/main/java/com/wavez/base/network/SafeApiCall.kt`
- Test: `core/network/src/test/java/com/wavez/base/network/SafeApiCallTest.kt`

**Interfaces:**
- Consumes: `com.wavez.base.common.AppError`, `com.wavez.base.common.UiState` (from `:core:common`, already built).
- Produces: `suspend fun <T> safeApiCall(dispatcher: CoroutineDispatcher = Dispatchers.IO, block: suspend () -> T): UiState<T>`.

- [ ] **Step 1: Write the failing tests**

Create `core/network/src/test/java/com/wavez/base/network/SafeApiCallTest.kt`:

```kotlin
package com.wavez.base.network

import com.wavez.base.common.AppError
import com.wavez.base.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class SafeApiCallTest {

    @Test
    fun `returns Success when block succeeds`() = runTest {
        val result = safeApiCall { "ok" }
        assertEquals(UiState.Success("ok"), result)
    }

    @Test
    fun `maps IOException to AppError Network`() = runTest {
        val exception = IOException("no connection")
        val result = safeApiCall<Unit> { throw exception }
        assertTrue(result is UiState.Error)
        val error = (result as UiState.Error).error
        assertTrue(error is AppError.Network)
        assertEquals(exception, (error as AppError.Network).cause)
    }

    @Test
    fun `maps HttpException to AppError Http with status code`() = runTest {
        val response = Response.error<Any>(404, "".toResponseBody("text/plain".toMediaType()))
        val result = safeApiCall<Unit> { throw HttpException(response) }
        assertTrue(result is UiState.Error)
        val error = (result as UiState.Error).error
        assertTrue(error is AppError.Http)
        assertEquals(404, (error as AppError.Http).code)
    }

    @Test
    fun `maps SerializationException to AppError Unknown`() = runTest {
        val exception = SerializationException("bad json")
        val result = safeApiCall<Unit> { throw exception }
        assertTrue(result is UiState.Error)
        val error = (result as UiState.Error).error
        assertTrue(error is AppError.Unknown)
        assertEquals(exception, (error as AppError.Unknown).cause)
    }

    @Test
    fun `maps unknown exception to AppError Unknown`() = runTest {
        val exception = IllegalStateException("boom")
        val result = safeApiCall<Unit> { throw exception }
        assertTrue(result is UiState.Error)
        assertTrue((result as UiState.Error).error is AppError.Unknown)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows CancellationException instead of catching it`() = runTest {
        safeApiCall<Unit> { throw CancellationException("cancelled") }
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.SafeApiCallTest"`
Expected: FAIL — `safeApiCall` unresolved reference.

- [ ] **Step 3: Implement `safeApiCall`**

Create `core/network/src/main/java/com/wavez/base/network/SafeApiCall.kt`:

```kotlin
package com.wavez.base.network

import com.wavez.base.common.AppError
import com.wavez.base.common.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

suspend fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    block: suspend () -> T,
): UiState<T> = withContext(dispatcher) {
    try {
        UiState.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        UiState.Error(AppError.Network(e))
    } catch (e: HttpException) {
        UiState.Error(AppError.Http(e.code()))
    } catch (e: SerializationException) {
        UiState.Error(AppError.Unknown(e))
    } catch (e: Exception) {
        UiState.Error(AppError.Unknown(e))
    }
}
```

- [ ] **Step 4: Run the tests to verify they pass**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.SafeApiCallTest"`
Expected: PASS (6 tests).

- [ ] **Step 5: Commit**

```bash
git add core/network/src/main/java/com/wavez/base/network/SafeApiCall.kt core/network/src/test/java/com/wavez/base/network/SafeApiCallTest.kt
git commit -m "Add safeApiCall to core:network"
```

---

### Task 3: `TokenProvider` + `AuthInterceptor`

**Files:**
- Create: `core/network/src/main/java/com/wavez/base/network/TokenProvider.kt`
- Create: `core/network/src/main/java/com/wavez/base/network/AuthInterceptor.kt`
- Test: `core/network/src/test/java/com/wavez/base/network/AuthInterceptorTest.kt`

**Interfaces:**
- Produces: `interface TokenProvider { fun currentToken(): String?; suspend fun refresh(): String? }`. `class AuthInterceptor(private val tokenProvider: TokenProvider) : okhttp3.Interceptor`.

- [ ] **Step 1: Write the failing tests**

Create `core/network/src/test/java/com/wavez/base/network/AuthInterceptorTest.kt`:

```kotlin
package com.wavez.base.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `adds Authorization header when token present`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val tokenProvider = object : TokenProvider {
            override fun currentToken() = "abc123"
            override suspend fun refresh(): String? = null
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        val recorded = server.takeRequest()
        assertEquals("Bearer abc123", recorded.getHeader("Authorization"))
    }

    @Test
    fun `does not add Authorization header when token absent`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val tokenProvider = object : TokenProvider {
            override fun currentToken(): String? = null
            override suspend fun refresh(): String? = null
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenProvider))
            .build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        val recorded = server.takeRequest()
        assertNull(recorded.getHeader("Authorization"))
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.AuthInterceptorTest"`
Expected: FAIL — `TokenProvider`/`AuthInterceptor` unresolved references.

- [ ] **Step 3: Implement `TokenProvider`**

Create `core/network/src/main/java/com/wavez/base/network/TokenProvider.kt`:

```kotlin
package com.wavez.base.network

interface TokenProvider {
    fun currentToken(): String?
    suspend fun refresh(): String?
}
```

- [ ] **Step 4: Implement `AuthInterceptor`**

Create `core/network/src/main/java/com/wavez/base/network/AuthInterceptor.kt`:

```kotlin
package com.wavez.base.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenProvider: TokenProvider) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.currentToken()
        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}
```

- [ ] **Step 5: Run the tests to verify they pass**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.AuthInterceptorTest"`
Expected: PASS (2 tests).

- [ ] **Step 6: Commit**

```bash
git add core/network/src/main/java/com/wavez/base/network/TokenProvider.kt core/network/src/main/java/com/wavez/base/network/AuthInterceptor.kt core/network/src/test/java/com/wavez/base/network/AuthInterceptorTest.kt
git commit -m "Add TokenProvider and AuthInterceptor to core:network"
```

---

### Task 4: `NetworkFactory` (Json / OkHttpClient / Retrofit builders) with an end-to-end wiring test

**Files:**
- Create: `core/network/src/main/java/com/wavez/base/network/NetworkFactory.kt`
- Test: `core/network/src/test/java/com/wavez/base/network/NetworkFactoryTest.kt`

**Interfaces:**
- Consumes: `TokenProvider`, `AuthInterceptor` (Task 3).
- Produces: `fun createJson(): Json`, `fun createOkHttpClient(debugEnabled: Boolean, tokenProvider: TokenProvider? = null): OkHttpClient`, `fun createRetrofit(baseUrl: String, okHttpClient: OkHttpClient, json: Json): Retrofit`.

This task's test is the single most important test in this module: it proves Retrofit 3.0.0 + OkHttp 5.4.0 + kotlinx.serialization 1.11.0 + `converter-kotlinx-serialization` 3.0.0 actually decode real JSON together end-to-end over a real (local, mock) HTTP call — these exact versions have never been combined in this repo before.

- [ ] **Step 1: Write the failing test**

Create `core/network/src/test/java/com/wavez/base/network/NetworkFactoryTest.kt`:

```kotlin
package com.wavez.base.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.http.GET

@Serializable
data class SampleDto(val id: Int, val name: String)

interface SampleApi {
    @GET("/sample")
    suspend fun getSample(): SampleDto
}

class NetworkFactoryTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `createJson ignores unknown keys`() {
        val json = createJson()
        val decoded = json.decodeFromString(SampleDto.serializer(), """{"id":1,"name":"a","extra":"ignored"}""")
        assertEquals(SampleDto(1, "a"), decoded)
    }

    @Test
    fun `createOkHttpClient with no tokenProvider has no AuthInterceptor`() {
        val client = createOkHttpClient(debugEnabled = false, tokenProvider = null)
        assertEquals(0, client.interceptors.count { it is AuthInterceptor })
    }

    @Test
    fun `createOkHttpClient with tokenProvider adds AuthInterceptor`() {
        val tokenProvider = object : TokenProvider {
            override fun currentToken() = "t"
            override suspend fun refresh(): String? = null
        }
        val client = createOkHttpClient(debugEnabled = false, tokenProvider = tokenProvider)
        assertEquals(1, client.interceptors.count { it is AuthInterceptor })
    }

    @Test
    fun `createRetrofit end-to-end decodes real JSON over HTTP`() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":42,"name":"widget"}""").setResponseCode(200))
        val client = createOkHttpClient(debugEnabled = false)
        val retrofit = createRetrofit(server.url("/").toString(), client, createJson())
        val api = retrofit.create(SampleApi::class.java)

        val result = api.getSample()

        assertEquals(SampleDto(42, "widget"), result)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.NetworkFactoryTest"`
Expected: FAIL — `createJson`/`createOkHttpClient`/`createRetrofit` unresolved references.

- [ ] **Step 3: Implement `NetworkFactory`**

Create `core/network/src/main/java/com/wavez/base/network/NetworkFactory.kt`:

```kotlin
package com.wavez.base.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

fun createJson(): Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

fun createOkHttpClient(
    debugEnabled: Boolean,
    tokenProvider: TokenProvider? = null,
): OkHttpClient = OkHttpClient.Builder()
    .apply {
        if (tokenProvider != null) {
            addInterceptor(AuthInterceptor(tokenProvider))
        }
        if (debugEnabled) {
            addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        }
    }
    .build()

fun createRetrofit(baseUrl: String, okHttpClient: OkHttpClient, json: Json): Retrofit =
    Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.NetworkFactoryTest"`
Expected: PASS (4 tests). If the end-to-end test fails on a converter/serialization wiring error (not a compile error), read the exact error — this is the one place in this plan where a real library-version incompatibility could surface; diagnose and fix following the same pattern as the Foundation plan's Task 1 (adjust the specific incompatible version, document why), rather than guessing.

- [ ] **Step 5: Commit**

```bash
git add core/network/src/main/java/com/wavez/base/network/NetworkFactory.kt core/network/src/test/java/com/wavez/base/network/NetworkFactoryTest.kt
git commit -m "Add NetworkFactory (Json/OkHttpClient/Retrofit builders) to core:network"
```

---

### Task 5: `NetworkMonitor`

**Files:**
- Create: `core/network/src/main/java/com/wavez/base/network/NetworkAvailabilityTracker.kt`
- Create: `core/network/src/main/java/com/wavez/base/network/NetworkMonitor.kt`
- Test: `core/network/src/test/java/com/wavez/base/network/NetworkAvailabilityTrackerTest.kt`

**Interfaces:**
- Produces: `internal class NetworkAvailabilityTracker` with `fun onNetworkAvailable(network: Any)`, `fun onNetworkLost(network: Any)`, `val isConnected: StateFlow<Boolean>`. `class NetworkMonitor(connectivityManager: ConnectivityManager) : DefaultLifecycleObserver` exposing `val isConnected: StateFlow<Boolean>` and `fun start()`.

`ConnectivityManager.NetworkCallback` requires real Android framework objects (`android.net.Network`) that are impractical to construct in a plain JVM unit test. Per this repo's established pattern (`LogcatLogger`'s `writeLog` seam in `:core:common`), the actual state-transition logic is extracted into a small testable class (`NetworkAvailabilityTracker`, using `Any` instead of `android.net.Network` so it has zero Android framework dependency) that the real, thin `NetworkMonitor` delegates to. Only `NetworkAvailabilityTracker` gets a unit test; `NetworkMonitor` itself is thin, untested glue (consistent with `LogcatLogger`'s own `writeLog` dispatch body, which is also untested glue around real `android.util.Log` calls).

- [ ] **Step 1: Write the failing test**

Create `core/network/src/test/java/com/wavez/base/network/NetworkAvailabilityTrackerTest.kt`:

```kotlin
package com.wavez.base.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkAvailabilityTrackerTest {

    @Test
    fun `isConnected is false initially`() {
        val tracker = NetworkAvailabilityTracker()
        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `isConnected becomes true when a network becomes available`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        assertTrue(tracker.isConnected.value)
    }

    @Test
    fun `isConnected becomes false when the only network is lost`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        tracker.onNetworkLost("wifi")
        assertFalse(tracker.isConnected.value)
    }

    @Test
    fun `isConnected stays true when one of two networks is lost`() {
        val tracker = NetworkAvailabilityTracker()
        tracker.onNetworkAvailable("wifi")
        tracker.onNetworkAvailable("cellular")
        tracker.onNetworkLost("wifi")
        assertTrue(tracker.isConnected.value)
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.NetworkAvailabilityTrackerTest"`
Expected: FAIL — `NetworkAvailabilityTracker` unresolved reference.

- [ ] **Step 3: Implement `NetworkAvailabilityTracker`**

Create `core/network/src/main/java/com/wavez/base/network/NetworkAvailabilityTracker.kt`:

```kotlin
package com.wavez.base.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NetworkAvailabilityTracker {

    private val activeNetworks = mutableSetOf<Any>()
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun onNetworkAvailable(network: Any) {
        activeNetworks += network
        _isConnected.value = activeNetworks.isNotEmpty()
    }

    fun onNetworkLost(network: Any) {
        activeNetworks -= network
        _isConnected.value = activeNetworks.isNotEmpty()
    }
}
```

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :core:network:testDebugUnitTest --tests "com.wavez.base.network.NetworkAvailabilityTrackerTest"`
Expected: PASS (4 tests).

- [ ] **Step 5: Implement `NetworkMonitor`**

Create `core/network/src/main/java/com/wavez/base/network/NetworkMonitor.kt`:

```kotlin
package com.wavez.base.network

import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import kotlinx.coroutines.flow.StateFlow

class NetworkMonitor(private val connectivityManager: ConnectivityManager) : DefaultLifecycleObserver {

    private val tracker = NetworkAvailabilityTracker()
    val isConnected: StateFlow<Boolean> = tracker.isConnected

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            tracker.onNetworkAvailable(network)
        }

        override fun onLost(network: Network) {
            tracker.onNetworkLost(network)
        }
    }

    fun start() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        connectivityManager.registerDefaultNetworkCallback(callback)
    }

    override fun onStop(owner: LifecycleOwner) {
        connectivityManager.unregisterNetworkCallback(callback)
    }
}
```

- [ ] **Step 6: Verify the whole module still builds**

Run: `./gradlew :core:network:build`
Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```bash
git add core/network/src/main/java/com/wavez/base/network/NetworkAvailabilityTracker.kt core/network/src/main/java/com/wavez/base/network/NetworkMonitor.kt core/network/src/test/java/com/wavez/base/network/NetworkAvailabilityTrackerTest.kt
git commit -m "Add NetworkMonitor (with testable NetworkAvailabilityTracker seam) to core:network"
```

---

### Task 6: Full project verification

**Files:** (none — verification only)

- [ ] **Step 1: Run the full test suite for the new module**

Run: `./gradlew :core:network:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, all 16 tests across `SafeApiCallTest` (6), `AuthInterceptorTest` (2), `NetworkFactoryTest` (4), `NetworkAvailabilityTrackerTest` (4) pass.

- [ ] **Step 2: Run a full project build**

Run: `./gradlew build`
Expected: `BUILD SUCCESSFUL` — confirms `:app`, `:core:common`, `:core:testing`, and `:core:network` all build together with no conflicts.

- [ ] **Step 3: Commit if the above steps required any fixes**

If Steps 1–2 required any code changes to pass, stage and commit them now with a message describing the fix. If no changes were needed, skip this step.

---

## Self-Review Notes

- **Spec coverage**: this plan covers design-spec §11 in full (Retrofit/OkHttp/kotlinx.serialization stack, `safeApiCall`/`AppError` mapping, `TokenProvider` auth seam, application-scoped `NetworkMonitor` generalizing the reference project's per-Activity `NetworkTracker`). It does not cover Hilt bindings for these types (`core.network.di.NetworkModule` from spec §10) — deferred to the DI wiring plan, consistent with the Foundation plan's own Hilt deferral.
- **Type consistency checked**: `TokenProvider` (Task 3) is the same type `NetworkFactory.createOkHttpClient` (Task 4) accepts; `AuthInterceptor` (Task 3) is what Task 4's tests assert on via `client.interceptors.count { it is AuthInterceptor }`; `NetworkAvailabilityTracker` (Task 5) is constructed and delegated to identically in both its own test and `NetworkMonitor`.
- **Correctness detail carried through deliberately**: `safeApiCall`'s `CancellationException` rethrow (Task 2) is specified exactly, with a dedicated test, because silently swallowing cancellation in a suspend function is a structured-concurrency bug that's easy to introduce accidentally and easy to miss in review if not called out explicitly.
