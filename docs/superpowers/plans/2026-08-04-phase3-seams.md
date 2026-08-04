# Kế hoạch: Phase 3 — Seam mới: `:core:remote-config`, `:core:analytics`, `:core:update` + `UpdateDialog`

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

## Context

Phase 3 theo spec v2 (`docs/superpowers/specs/2026-08-04-base-app-architecture-design.md`) §8 (Remote config), §9 (Analytics & Crash), §10 (Force update). Cung cấp 3 module seam mới **default-first** (mặc định no-op hoạt động được, app có backend/SDK thật tự bind implementation) + `UpdateDialog` trong `:core:designsystem` + wire use case đầu tiên (ads kill-switch) + "Check for updates" ở Settings.

Pattern binding: `@BindsOptionalOf` (như `PremiumGate`) — để app sau này bind implementation thật mà không gặp `[Dagger/DuplicateBindings]`; call site inject `Optional<T>` và fallback default.

## Global Constraints

- Module mới dùng `wzbase.android.library` + `wzbase.android.hilt` (convention plugin Phase 0).
- `:core:designsystem` **không** phụ thuộc `:core:update` — `UpdateDialog` nhận param thuần (title/message/isMandatory), app map `UpdateInfo` → param.
- Default-first: `NoOp*` hoạt động ngay, app bật khi có thật.
- TDD: test JVM cho seam + no-op + `SettingsViewModel.checkForUpdates`.

## Not covered

- Backend/SDK thật (Firebase Remote Config, Adjust, update-check server); track analytics thật; `:core:database`.

---

### Task 1: `:core:remote-config` (seam + no-op + DI) + ads kill-switch wiring

**Files:**
- Modify: `settings.gradle.kts` — `include(":core:remote-config")`
- Create: `core/remote-config/build.gradle.kts` (plugins `wzbase.android.library` + `wzbase.android.hilt`)
- Create: `core/remote-config/src/main/java/com/wavez/base/remoteconfig/RemoteConfig.kt`
- Create: `core/remote-config/src/main/java/com/wavez/base/remoteconfig/di/RemoteConfigModule.kt`
- Create: `core/remote-config/src/test/java/com/wavez/base/remoteconfig/NoOpRemoteConfigTest.kt`
- Modify: `app/build.gradle.kts` — `implementation(project(":core:remote-config"))`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/WzBaseApplication.kt` — inject `Optional<RemoteConfig>` (fallback `NoOpRemoteConfig`), wire `loadWhen`/`showWhen`, `applicationScope.launch { remoteConfig.refresh() }`

```kotlin
interface RemoteConfig {
    suspend fun refresh()
    fun isAdsEnabled(): Boolean
}

class NoOpRemoteConfig : RemoteConfig {
    override suspend fun refresh() = Unit
    override fun isAdsEnabled(): Boolean = true
}
```

`WzBaseApplication`:
```kotlin
@Inject lateinit var remoteConfigOptional: Optional<RemoteConfig>
private val remoteConfig: RemoteConfig get() = remoteConfigOptional.orElse(NoOpRemoteConfig())
...
applicationScope.launch { remoteConfig.refresh() }
AdFlow.initialize(this) {
    ...
    loadWhen { !premiumGate.isPremiumBlocking() && remoteConfig.isAdsEnabled() }
    showWhen { !premiumGate.isPremiumBlocking() && remoteConfig.isAdsEnabled() }
}
```

**Test:** `NoOpRemoteConfig` — `refresh()` không throw, `isAdsEnabled() == true`.

**Verify:** `./gradlew :core:remote-config:testDebugUnitTest :app:assembleDebug`.

---

### Task 2: `:core:analytics` (seam + no-op + DI)

**Files:**
- Modify: `settings.gradle.kts` — `include(":core:analytics")`
- Create: `core/analytics/build.gradle.kts`
- Create: `core/analytics/src/main/java/com/wavez/base/analytics/AnalyticsTracker.kt`
- Create: `core/analytics/src/main/java/com/wavez/base/analytics/di/AnalyticsModule.kt`
- Create: `core/analytics/src/test/java/com/wavez/base/analytics/NoOpAnalyticsTrackerTest.kt`
- Modify: `app/build.gradle.kts` — `implementation(project(":core:analytics"))`

```kotlin
interface AnalyticsTracker {
    fun trackEvent(name: String, params: Map<String, Any?> = emptyMap())
}

class NoOpAnalyticsTracker : AnalyticsTracker {
    override fun trackEvent(name: String, params: Map<String, Any?>) = Unit
}
```

**Test:** `trackEvent` không throw (params bất kỳ).

**Verify:** `./gradlew :core:analytics:testDebugUnitTest`.

---

### Task 3: `:core:update` (seam + no-op + DI) + `UpdateDialog` (designsystem)

**Files:**
- Modify: `settings.gradle.kts` — `include(":core:update")`
- Create: `core/update/build.gradle.kts`
- Create: `core/update/src/main/java/com/wavez/base/update/UpdateChecker.kt` (`UpdateInfo`, `UpdateChecker`, `NoOpUpdateChecker`)
- Create: `core/update/src/main/java/com/wavez/base/update/di/UpdateModule.kt`
- Create: `core/update/src/test/java/com/wavez/base/update/NoOpUpdateCheckerTest.kt`
- Create: `core/designsystem/src/main/java/com/wavez/base/designsystem/UpdateDialog.kt`
- Modify: `app/build.gradle.kts` — `implementation(project(":core:update"))`

```kotlin
data class UpdateInfo(
    val latestVersionCode: Int,
    val minVersionCode: Int,
    val releaseNotes: String? = null,
)

interface UpdateChecker {
    /** `null` = current version is fine (or no backend is wired). */
    suspend fun checkCurrentVersion(): UpdateInfo?
}

class NoOpUpdateChecker : UpdateChecker {
    override suspend fun checkCurrentVersion(): UpdateInfo? = null
}
```

`UpdateDialog` (designsystem, param thuần):
```kotlin
@Composable
fun UpdateDialog(
    title: String,
    message: String,
    isMandatory: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
)
```
`isMandatory` → không cho dismiss (bỏ dismissButton). Dùng material3 `AlertDialog`.

**Test:** `NoOpUpdateChecker` — `checkCurrentVersion() == null`.

**Verify:** `./gradlew :core:update:testDebugUnitTest :core:designsystem:compileDebugKotlin`.

---

### Task 4: Settings — "Check for updates" (VM + Activity)

**Files:**
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/SettingsViewModel.kt` — inject `Optional<UpdateChecker>` + `AppLinks`; thêm `checkForUpdates()`; event `UpdateAvailableEvent(updateInfo, playStoreUrl)` / `NoUpdateEvent`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/feature/settings/ui/SettingsActivity.kt` — nút "Check for updates"; xử lý event → `UpdateDialog` (mandatory = `BuildConfig.VERSION_CODE < minVersionCode`; onUpdate → `startActivity(rateIntent(playStoreUrl))`); `NoUpdateEvent` → Toast "You're up to date"
- Modify: `app/src/test/java/com/wavez/wzandroidbase/feature/settings/SettingsViewModelTest.kt` — cập nhật constructor + test `checkForUpdates`

**Test:** fake `UpdateChecker` trả `UpdateInfo` → emit `UpdateAvailableEvent`; trả `null` → emit `NoUpdateEvent`; `Optional.empty()` → `NoOpUpdateChecker` path (null → NoUpdateEvent).

**Verify:** `./gradlew :app:testDebugUnitTest :app:assembleDebug`.

---

### Task 5: Full verification + review + merge + docs

- `./gradlew clean build` xanh; `:app:assembleDebugAndroidTest` xanh.
- Review toàn nhánh trước merge.
- Sau merge: cập nhật `docs/PROJECT_STATUS.md` (Phase 3 xong → Phase 4) + plan doc.

## Xác minh tổng thể

- 3 module seam mới build + test xanh, default no-op hoạt động.
- Ads kill-switch: `loadWhen/showWhen` giờ đọc `remoteConfig.isAdsEnabled()` (compose với `PremiumGate` tại call site).
- Settings có "Check for updates" → hiển thị `UpdateDialog` khi có bản mới; không có → "You're up to date".
