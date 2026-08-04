# Kế hoạch: Triển khai `:core:billing` + `PremiumGate` + fix crash-guard `AdGatedNavigator` (I4 một phần)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

## Context

Đây là phần tiếp theo của kế hoạch audit trước đó (`docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md`). Bước 0 (dọn worktree cũ) và Bước 1 (review + fix chất lượng code trên `master`) đã hoàn thành và merge — xem `docs/PROJECT_STATUS.md` để biết toàn bộ trạng thái hiện tại. Bước 2 — xây `:billing` — **chưa bắt đầu**, đây là kế hoạch chi tiết cho bước đó.

Tôi đã đọc lại spec §4/§5/§12/§13, đọc toàn bộ code hiện có liên quan (`AdServingPolicy`, `AdsModule`, `AdGatedNavigator`, `WzBaseApplication`, `CoreConfigurationModule`, `NetworkConfig`/`NetworkModule` làm template), và fetch trực tiếp source thật của `billing_library` từ GitHub (không có local clone, không có git tag — sẽ pin theo commit SHA qua jitpack, giống cách `adflow-admob` đã resolve qua jitpack). User đã xác nhận các quyết định sau qua `AskUserQuestion`:
- Module đặt tại **`:core:billing`** (không phải `:billing` như spec gốc) — nhất quán với tiền lệ thực tế `:core:ads` đã lệch spec tương tự (gap #9 trong backlog).
- I4 (`AdGatedNavigator` có thể crash khi gọi placement chưa đăng ký) chỉ **fix crash-guard** trong plan này (bọc `runCatching`), **hoãn AdGateway seam đầy đủ** (rewarded/appOpen/banner/native) sang plan riêng sau.

### Quyết định kiến trúc — dùng `PremiumGate` (theo spec), thay thế `AdServingPolicy` đã có trên master

Ban đầu tôi định tận dụng `AdServingPolicy` (`canLoad(placementId)`/`canShow(placementId)`) đã có sẵn trên master thay vì thêm `PremiumGate` mới, để tránh 2 cơ chế gate song song. Sau khi thảo luận với user, quyết định đổi hướng — lý do:

1. **`placementId` không mang lại giá trị thật cho billing.** Logic per-placement (adUnit nào, điều kiện gì) đã nằm sẵn ở call site `AdFlow.initialize { interstitial(PLACEMENT_ID) { loadWhen {...} } }`. `EntitlementRepositoryImpl` sẽ luôn trả cùng 1 giá trị bất kể `placementId` — tham số này là độ phức tạp thừa.
2. **Tên "AdServingPolicy" ép `:billing` phải "nói ngôn ngữ của ads"** dù bản chất nó chỉ biết 1 việc: user có premium hay không. `PremiumGate` (`fun interface { fun isPremiumBlocking(): Boolean }`) domain-neutral, đúng bản chất, tái dùng được cho các tính năng premium khác ngoài ads sau này.
3. **User đặt câu hỏi bổ sung**: ngoài premium, việc chặn ads có thể còn phụ thuộc **remote config** (kill-switch/feature-flag server) — đây là 1 mối quan tâm hoàn toàn độc lập, đến từ module khác, không liên quan billing. Nếu nhét cả 2 vào chung 1 interface `AdServingPolicy` sẽ tái diễn đúng anti-pattern "God class trộn nhiều mối quan tâm" (spec mục 2.2 #1). Hướng đúng: mỗi điều kiện là 1 gate riêng, **compose tại call site** bằng `&&` (`loadWhen { !premiumGate.isPremiumBlocking() && adsRemoteConfig.isAdsEnabled() }`), không phải trong 1 policy tổng. Remote-config gate **không có hạ tầng, không xây trong plan này** — chỉ đảm bảo thiết kế không cản trở việc thêm nó sau (thêm 1 interface mới + sửa 1 dòng ở `loadWhen`, không đụng `PremiumGate`).

Vì `:billing` chưa build và `AdServingPolicy` mới chỉ có 1 điểm dùng (`WzBaseApplication`), đây là thời điểm rẻ nhất để đổi đúng shape — plan này bao gồm việc **migrate `AdServingPolicy` → `PremiumGate`** trên code đã có ở master (Task 1), trước khi xây `:billing`.

## `billing_library` được thêm làm git submodule (jitpack đã thử và thất bại thật sự)

Lúc đầu định resolve qua jitpack (pin commit SHA, giống `adflow-admob`) theo yêu cầu "nếu dùng được jitpack thì cứ dùng". Task 2 đã thử thật và **jitpack build fail** — không phải do sai SHA (repo `wzlibs/billing_library` chỉ có đúng 1 commit, `b58f47e11f23299793bcb1c97f796229e3f3bb77`, không có tag), mà do lỗi cấu trúc thật sự: `billing_library`'s `build.gradle` dùng `plugins { id 'com.android.library'; id 'org.jetbrains.kotlin.android' }` **không kèm version**, và repo đó **không có `settings.gradle`/`pluginManagement` ở gốc** — nên khi jitpack build nó như 1 project độc lập, Gradle không resolve được version cho 2 plugin id đó. Log build thật từ jitpack (`GET jitpack.io/api/builds/com.github.wzlibs/billing_library/b58f47e1`):
```
Plugin [id: 'com.android.library'] was not found in any of the following sources:
- Gradle Core Plugins (plugin is not in 'org.gradle' namespace)
- Plugin Repositories (plugin dependency must include a version number for this source)
```
Đây là lỗi tác giả thư viện (thiếu root `settings.gradle`) — không tự sửa được từ phía `WzAndroidBase`, và không có commit nào khác để thử.

**Vì sao submodule giải quyết đúng vấn đề này**: khi include `billing_library` làm 1 subproject thật trong chính multi-project build của `WzAndroidBase` (không phải build độc lập như jitpack làm), nó **thừa hưởng `pluginManagement` của `settings.gradle.kts` gốc** — chỉ cần khai version cho 2 plugin id đó ở `pluginManagement.plugins {}` là đủ, không cần sửa file nào trong `billing_library`. Đây chính là cơ chế submodule mà user đề xuất ban đầu, giờ có bằng chứng kỹ thuật cụ thể tại sao nó là lựa chọn đúng thay vì chỉ là sở thích.

**Điều kiện "sau này lib đổi thì phải pull về được"**: submodule đáp ứng qua `cd billing-library && git pull origin main && cd .. && git add billing-library && git commit` (pin theo commit mới), tương đương thao tác bump version với jitpack, chỉ khác cơ chế.

### Cập nhật — đã phát hiện thêm 1 xung đột thứ 2, đã sửa upstream

Khi thêm submodule thật (Task 2), `pluginManagement.plugins` giải quyết đúng vấn đề version như dự đoán, nhưng lộ ra 1 xung đột **khác**, sâu hơn: `billing-library/build.gradle` áp `id 'org.jetbrains.kotlin.android'` tường minh, trong khi AGP 9.2.1 (dùng khắp `WzAndroidBase`) mặc định bật "built-in Kotlin support" (`android.builtInKotlin=true`) — cả 2 cùng cố tạo Gradle extension tên `kotlin` → `Cannot add extension with name 'kotlin'`. User chọn hướng "sửa `billing_library` upstream". Đã xác nhận có quyền push (org `wzlibs`), và đã sửa + push trực tiếp lên `main`:
- Bỏ `id 'org.jetbrains.kotlin.android'` khỏi `plugins {}`.
- Đổi `android { kotlinOptions { jvmTarget = '11' } }` (DSL do plugin Kotlin cũ cung cấp, không còn tồn tại) sang `kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_11 } }` (DSL do chính AGP built-in Kotlin cung cấp).

Commit fix: `6fe5d8f` (`main`, `wzlibs/billing_library`) — verify bằng `./gradlew :billing-library:assembleDebug` + `./gradlew build` toàn project, cả 2 xanh. **HEAD thực tế của submodule trong plan này là `6fe5d8f`, không phải `b58f47e1`** như phần trên mô tả (phần trên giữ nguyên vì mô tả đúng những gì đã xảy ra tại thời điểm đó — không sửa lại lịch sử). `pluginManagement.plugins` trong Task 2 chỉ còn cần khai version cho `com.android.library`, không cần `org.jetbrains.kotlin.android` nữa (đã bỏ, vì `billing_library` không còn áp dụng plugin đó).

## Những gì đã xác nhận từ `billing_library` thật (fetch qua GitHub API, repo `wzlibs/billing_library`, HEAD hiện tại commit `b58f47e1`)

```kotlin
package com.src.billing_library

interface BillingLibrary {
    fun setPurchaseUpdateListener(listener: ((PurchaseUpdate) -> Unit)?)
    suspend fun connect(): BillingConnectionResult
    suspend fun queryProductDetailsAndPurchases(products: List<BillingProduct>): BillingQueryResult
    fun purchase(activity: Activity, productId: String)
    suspend fun restorePurchases(): List<PurchasedItem>
    fun endConnection()
}

class GooglePlayBillingLibrary(context: Context, adjustTracker: AdjustIapTracker? = null) : BillingLibrary
class AdjustIapTracker(context: Context, private val eventToken: String)  // optional, app-supplied

// models (com.src.billing_library.model.*)
data class BillingProduct(val productId: String, val type: BillingProductType)
enum class BillingProductType { SUBS, CONSUMABLE, NON_CONSUMABLE }
sealed class BillingConnectionResult { object Connected; object Disconnected; object Failed }
data class BillingQueryResult(val productDetails: List<BillingProductDetail>, val purchaseRecords: List<PurchaseRecord>)
data class PurchaseRecord(val productId: String, val purchaseToken: String, val purchaseTime: Long, val orderId: String, val isPurchased: Boolean, val isAcknowledged: Boolean)
data class PurchasedItem(val record: PurchaseRecord, val productDetail: BillingProductDetail?)
sealed class PurchaseUpdate { data class Succeeded(val purchases: List<PurchasedItem>); object AlreadyOwned; object UserCanceled; object Error }
```

Thư viện **không trả về ngày hết hạn subscription trực tiếp** (chỉ `purchaseTime`, không có `expiresAtMs`) — tính expiry chính xác cần Play Developer API phía server, ngoài phạm vi base (đúng spec §16: "no server-side entitlement validation backend, only the seam for it"). Vậy `EntitlementState.Premium.expiresAtMs` sẽ luôn là `null` ở tầng base — app nào cần expiry thật tự nối server riêng sau.

`GooglePlayBillingLibrary`'s build.gradle target compileSdk 36/minSdk 22, dùng `com.android.billingclient:billing:8.3.0`, tương thích `:core:billing`'s compileSdk 37/minSdk 24 (theo convention plugin `wzbase.android.library`).

## Global Constraints (kế thừa từ Foundation plan, áp dụng lại)

- `compileSdk = 37`, `minSdk = 24`, Java/Kotlin 17, dùng `id("wzbase.android.library")`.
- Namespace `com.wavez.base.billing`; package chia theo layer (`.di`, không chia theo feature).
- `EntitlementRepository`/`PremiumGate` là types công khai của `:core:billing` → mọi dependency mà signature các hàm public expose ra ngoài (billing_library's `BillingConnectionResult`, `PurchasedItem`) phải khai `api`, không phải `implementation` (đúng bug class đã bắt được nhiều lần trước đây — xem `core/network/build.gradle.kts` làm ví dụ `api(libs.retrofit.core)`).
- Hilt module nằm trong `di` sub-package (`com.wavez.base.billing.di.BillingModule`), 1 Hilt module 1 module — không gộp vào `CoreConfigurationModule` của `:app` (trừ phần config app-specific như product ID, giống cách `NetworkConfig`/`DataStoreConfig` đã làm).
- Không dùng `GlobalScope`. Repo hiện **chưa có** app-scope `CoroutineScope` nào (đã grep xác nhận) — plan này bổ sung `@ApplicationScope` vào `:core:common` vì `WzBaseApplication.onCreate()` không phải hàm `suspend` nhưng cần gọi `EntitlementRepository.connect()`.
- Test-first (TDD) như các plan trước: `FakeBillingLibrary` (implement trực tiếp interface `BillingLibrary` của thư viện thật) để test `EntitlementRepositoryImpl` không cần Robolectric/Play Billing thật. `MainDispatcherRule`/`Turbine` cho `StateFlow`.

## Not covered by this plan (để lại cho plan sau)

- AdGateway seam đầy đủ (interface `AdGateway`, `AdFlowGateway`, `FakeAdGateway`, hỗ trợ rewarded/appOpen/banner/native) — phần còn lại của I4.
- `AdsRemoteConfig`/remote-config gate cho ads — chưa có hạ tầng, chưa có yêu cầu cụ thể. Thiết kế `PremiumGate` không cản trở việc thêm sau (compose tại call site bằng `&&`).
- I3 (đồng bộ `ViewShowcaseActivity` dùng Hilt), I6/I8 (test `:core:ui`/`:core:designsystem`), I11 (convention plugin Hilt/Compose), `:core:database`, `:ads-compose`, `LocaleDelegate`.
- Không thêm UI showcase cho billing trong `:app` (không thêm nút "Restore purchases" vào `ShowcaseViewModel`) — `ShowcaseViewModel` hiện dùng chung cho cả `ViewShowcaseActivity` (chưa có Hilt DI nhất quán, xem I3) lẫn `ComposeShowcaseActivity`; mở rộng nó ngay bây giờ sẽ lấn sang phạm vi I3 chưa được duyệt. Xác minh việc nối dây (wiring) qua unit test + kiểm tra Hilt component sinh ra (`:app:hiltJavaCompileDebug` xanh), không qua UI thật.
- Không tính expiry thật (`expiresAtMs` luôn `null`) — cần backend riêng, ngoài phạm vi base.

---

### Task 1: Migrate `AdServingPolicy` → `PremiumGate` (code đã có trên master)

**Files:**
- Delete: `core/common/src/main/java/com/wavez/base/common/AdServingPolicy.kt`
- Create: `core/common/src/main/java/com/wavez/base/common/PremiumGate.kt`
- Modify: `core/ads/src/main/java/com/wavez/base/ads/di/AdsModule.kt`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/WzBaseApplication.kt`

```kotlin
// PremiumGate.kt
package com.wavez.base.common

/** Whether ad-serving (or other premium-gated behavior) should be blocked for the current user. */
fun interface PremiumGate {
    fun isPremiumBlocking(): Boolean
}

class AllowAllPremiumGate : PremiumGate {
    override fun isPremiumBlocking(): Boolean = false
}
```

`AdsModule.kt` — đổi `@BindsOptionalOf abstract fun bindOptionalAdServingPolicy(): AdServingPolicy` thành `bindOptionalPremiumGate(): PremiumGate` (giữ nguyên docstring giải thích lý do `@BindsOptionalOf`-only, chỉ đổi type). `WzBaseApplication.kt` — đổi `Optional<AdServingPolicy>` → `Optional<PremiumGate>`, `AllowAllAdServingPolicy` → `AllowAllPremiumGate`, và:
```kotlin
loadWhen { !premiumGate.isPremiumBlocking() }
showWhen { !premiumGate.isPremiumBlocking() }
```
(thay cho `adServingPolicy.canLoad(...)`/`canShow(...)`).

**Test:** cập nhật test hiện có (nếu có test cho `AdServingPolicy`/`AllowAllAdServingPolicy`) sang `PremiumGate`/`AllowAllPremiumGate`.

**Verify:** `./gradlew :core:common:testDebugUnitTest :core:ads:testDebugUnitTest :app:assembleDebug` xanh.

---

### Task 2: Thêm submodule `billing-library` + Gradle plumbing + `:core:billing` module skeleton

**Files:**
- Create: `.gitmodules` (tự sinh bởi `git submodule add`)
- Create: `billing-library/` (nội dung submodule, không sửa gì bên trong)
- Modify: `settings.gradle.kts` (root) — `pluginManagement.plugins` thêm version cho `com.android.library` và `org.jetbrains.kotlin.android`, thêm `include(":billing-library")` và `include(":core:billing")`
- Create: `core/billing/build.gradle.kts`
- Create: `core/billing/.gitignore` (copy từ `core/network/.gitignore` hoặc `core/ads/.gitignore`)

**Bước 1 — thêm submodule** (chạy ở thư mục gốc repo, tức worktree hiện tại):
```bash
git submodule add https://github.com/wzlibs/billing_library.git billing-library
```
Dùng URL `https`, không phải `git@` — tránh phụ thuộc SSH key khi người khác clone `WzAndroidBase` sau này (repo `billing_library` là public, `https` đọc được không cần auth). Kết quả: `.gitmodules` mới với `path = billing-library`, `url = https://github.com/wzlibs/billing_library.git`; thư mục `billing-library/` chứa source thật tại HEAD (`b58f47e11f23299793bcb1c97f796229e3f3bb77`) — **không sửa bất kỳ file nào trong đó**.

**Bước 2 — `settings.gradle.kts` (root)** — thêm version cho 2 plugin mà `billing-library/build.gradle` áp dụng không kèm version (`id 'com.android.library'`, `id 'org.jetbrains.kotlin.android'`), để Gradle resolve được khi build như 1 subproject bình thường của chính project này (khác hẳn jitpack — jitpack build nó độc lập, không có `pluginManagement` nào cả nên fail; ở đây nó thừa hưởng `pluginManagement` gốc):
```kotlin
pluginManagement {
    includeBuild("build-logic")
    repositories { /* giữ nguyên */ }
    plugins {
        id("com.android.library") version "9.2.1"          // khớp `agp` trong libs.versions.toml
        id("org.jetbrains.kotlin.android") version "2.2.10" // khớp `kotlin` trong libs.versions.toml
    }
}
...
include(":billing-library")
include(":core:billing")
```

**Bước 3 — `core/billing/build.gradle.kts`:**
```kotlin
plugins {
    id("wzbase.android.library")
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.wavez.base.billing"
}

dependencies {
    api(project(":core:common"))
    implementation(project(":core:datastore"))
    api(project(":billing-library"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
}
```
`api(project(":billing-library"))` (không phải `implementation`) — types của thư viện (`BillingConnectionResult`, `PurchasedItem`, ...) sẽ xuất hiện trong signature công khai của `EntitlementRepository` (Task 4), đúng bug class `implementation` vs `api` đã gặp nhiều lần trước đây. Không tạo `src/main/AndroidManifest.xml` cho `:core:billing` — theo đúng tiền lệ `:core:ads` (permission `com.android.vending.BILLING` do chính `com.android.billingclient:billing` khai báo và merge, `billing-library`/`:core:billing` không cần khai lại).

**Cách cập nhật khi `billing_library` có thay đổi mới**: `cd billing-library && git checkout main && git pull && cd ..`, sau đó `git add billing-library && git commit -m "chore: bump billing_library submodule"` — pin sang commit mới, không cần sửa gì ở `:core:billing`.

**Verify:**
- `git submodule status` hiện đúng `billing-library` tại commit `6fe5d8f` (sau fix upstream — xem "Cập nhật" ở đầu file), không phải `b58f47e1`.
- `./gradlew :billing-library:assembleDebug` build thành công độc lập (xác nhận `com.android.library`/`org.jetbrains.kotlin.android` resolve đúng version qua `pluginManagement`).
- `./gradlew build` toàn project vẫn xanh (`:core:billing` rỗng chưa có source, chỉ mới có dependency).

---

### Task 3: `EntitlementState` + `BillingProductConfig`

**Files:**
- Create: `core/billing/src/main/java/com/wavez/base/billing/EntitlementState.kt`
- Create: `core/billing/src/main/java/com/wavez/base/billing/BillingProductConfig.kt`
- Create: `core/billing/src/test/java/com/wavez/base/billing/BillingProductConfigTest.kt`

```kotlin
// EntitlementState.kt
package com.wavez.base.billing

sealed interface EntitlementState {
    data object Unknown : EntitlementState
    data object Free : EntitlementState
    data class Premium(val expiresAtMs: Long? = null) : EntitlementState
}
```

```kotlin
// BillingProductConfig.kt — per-app config, giống pattern NetworkConfig/DataStoreConfig
package com.wavez.base.billing

import com.src.billing_library.model.product.BillingProduct

data class BillingProductConfig(
    val premiumProductIds: Set<String>,
    val subs: List<BillingProduct>,
    val inApp: List<BillingProduct> = emptyList(),
) {
    init {
        require(premiumProductIds.isNotEmpty()) { "premiumProductIds must not be empty." }
    }
}
```
`premiumProductIds` tách riêng khỏi `subs`/`inApp` vì không phải mọi sản phẩm mua được đều mở khoá premium (app có thể bán 1 sản phẩm consumable không liên quan ads/premium) — dùng để tính `EntitlementState` ở Task 4.

**Test:** `BillingProductConfigTest` — `init` ném `IllegalArgumentException` khi `premiumProductIds` rỗng.

**Verify:** `./gradlew :core:billing:testDebugUnitTest`.

---

### Task 4: `EntitlementRepository` + `EntitlementRepositoryImpl` (core logic, TDD)

**Files:**
- Create: `core/billing/src/main/java/com/wavez/base/billing/EntitlementRepository.kt`
- Create: `core/billing/src/main/java/com/wavez/base/billing/EntitlementRepositoryImpl.kt`
- Create: `core/billing/src/test/java/com/wavez/base/billing/FakeBillingLibrary.kt`
- Create: `core/billing/src/test/java/com/wavez/base/billing/EntitlementRepositoryImplTest.kt`
- Create: `core/testing/src/main/java/com/wavez/base/testing/FakeEntitlementRepository.kt` (spec §15 — fake cho consumer khác dùng test)

```kotlin
// EntitlementRepository.kt
package com.wavez.base.billing

import android.app.Activity
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.flow.StateFlow

interface EntitlementRepository {
    val state: StateFlow<EntitlementState>
    suspend fun connect(): BillingConnectionResult
    fun purchase(activity: Activity, productId: String)
    suspend fun restore(): List<PurchasedItem>
}
```
Lưu ý: `purchase()` **không** `suspend` — hàm gốc `BillingLibrary.purchase()` không suspend (kết quả trả về qua `setPurchaseUpdateListener`, không phải return value), nên wrap suspend ở đây không có tác dụng gì, sẽ gây hiểu lầm là hàm chờ được kết quả. Đây là deviation nhỏ so với chữ ký gợi ý trong spec §13 (ghi lý do trong code comment).

`EntitlementRepositoryImpl` — logic chính (viết test trước theo TDD, dùng `FakeBillingLibrary` tự tạo implement `BillingLibrary`):
```kotlin
class EntitlementRepositoryImpl @Inject constructor(
    private val billingLibrary: BillingLibrary,
    private val config: BillingProductConfig,
    private val preferencesStore: PreferencesStore,
) : EntitlementRepository {

    private val _state = MutableStateFlow<EntitlementState>(EntitlementState.Unknown)
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    @Volatile private var cachedIsPremium: Boolean = false

    override suspend fun connect(): BillingConnectionResult {
        cachedIsPremium = preferencesStore.observe(IS_PREMIUM_KEY, false).first()
        _state.value = if (cachedIsPremium) EntitlementState.Premium() else EntitlementState.Unknown
        billingLibrary.setPurchaseUpdateListener(::onPurchaseUpdate)
        val result = billingLibrary.connect()
        if (result is BillingConnectionResult.Connected) refreshEntitlement()
        return result
    }

    override fun purchase(activity: Activity, productId: String) =
        billingLibrary.purchase(activity, productId)

    override suspend fun restore(): List<PurchasedItem> {
        val restored = billingLibrary.restorePurchases()
        applyPurchases(restored.map { it.record })
        return restored
    }

    private fun onPurchaseUpdate(update: PurchaseUpdate) {
        if (update is PurchaseUpdate.Succeeded) applyPurchases(update.purchases.map { it.record })
    }

    private suspend fun refreshEntitlement() {
        val query = billingLibrary.queryProductDetailsAndPurchases(config.subs + config.inApp)
        applyPurchases(query.purchaseRecords)
    }

    private suspend fun applyPurchases(records: List<PurchaseRecord>) {
        val isPremium = records.any { it.isPurchased && it.productId in config.premiumProductIds }
        cachedIsPremium = isPremium
        _state.value = if (isPremium) EntitlementState.Premium() else EntitlementState.Free
        preferencesStore.set(IS_PREMIUM_KEY, isPremium)
    }

    private companion object {
        val IS_PREMIUM_KEY = booleanPreferencesKey("billing_is_premium_cached")
    }
}
```
`onPurchaseUpdate` gọi từ callback không-suspend của `setPurchaseUpdateListener` — cần 1 `CoroutineScope` nội bộ (inject `@ApplicationScope`, xem Task 6) để `launch { applyPurchases(...) }` từ đó. Snippet trên minh hoạ luồng chính, phần wiring scope để implementer hoàn thiện type-safe theo TDD, không chép nguyên văn.

**Test cases bắt buộc (TDD, viết trước khi implement):**
1. `connect()` gọi `billingLibrary.connect()` và trả đúng kết quả.
2. Sau `connect()` thành công + `queryProductDetailsAndPurchases` trả về purchase record có `productId` nằm trong `premiumProductIds` và `isPurchased = true` → `state.value` là `EntitlementState.Premium`.
3. Không có purchase record nào khớp → `state.value` là `EntitlementState.Free`.
4. `restore()` cập nhật `state` giống `connect()`.
5. Purchase update qua listener (`PurchaseUpdate.Succeeded`) cập nhật `state` real-time không cần gọi lại `connect()`.
6. `cachedIsPremium` (kiểm qua `PremiumGate.isPremiumBlocking()` ở Task 5) phản ánh đúng cache đã lưu.

`FakeEntitlementRepository` trong `:core:testing` — implement `EntitlementRepository`, cho phép test tự set `state` qua `MutableStateFlow` public setter, giống style `FakeNavigator`.

**Verify:** `./gradlew :core:billing:testDebugUnitTest :core:testing:testDebugUnitTest`.

---

### Task 5: `EntitlementRepositoryImpl` implement `PremiumGate`

**Files:**
- Modify: `core/billing/src/main/java/com/wavez/base/billing/EntitlementRepositoryImpl.kt` — implement thêm `PremiumGate`
- Modify: `core/billing/src/test/java/com/wavez/base/billing/EntitlementRepositoryImplTest.kt`

```kotlin
class EntitlementRepositoryImpl @Inject constructor(...) : EntitlementRepository, PremiumGate {
    ...
    override fun isPremiumBlocking(): Boolean = cachedIsPremium
}
```
1 class đóng cả 2 vai trò (nguồn sự thật duy nhất `state`/`cachedIsPremium`) — không tách class riêng vì sẽ phải đồng bộ 2 nơi giữ cùng 1 cache, không cần thiết.

**Test:** premium → `isPremiumBlocking()` trả `true`; free/unknown → trả `false`.

**Verify:** `./gradlew :core:billing:testDebugUnitTest`.

---

### Task 6: DI wiring — `@ApplicationScope` (`:core:common`) + `di/BillingModule.kt` (`:core:billing`) + nối `:app`

**Files:**
- Modify: `core/common/src/main/java/com/wavez/base/common/di/CommonModule.kt` — thêm `@ApplicationScope` qualifier + provider
- Create: `core/billing/src/main/java/com/wavez/base/billing/di/BillingModule.kt`
- Modify: `app/build.gradle.kts` — thêm `implementation(project(":core:billing"))`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/WzBaseApplication.kt` — inject `EntitlementRepository` + `@ApplicationScope CoroutineScope`, launch `connect()`
- Modify: `app/src/main/java/com/wavez/wzandroidbase/di/CoreConfigurationModule.kt` — thêm `provideBillingProductConfig()`

**`CommonModule.kt` (thêm vào file đã có, giữ nguyên phần cũ):**
```kotlin
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

// trong object CommonModule:
@Provides
@Singleton
@ApplicationScope
fun provideApplicationScope(dispatcherProvider: DispatcherProvider): CoroutineScope =
    CoroutineScope(SupervisorJob() + dispatcherProvider.default)
```

**`di/BillingModule.kt`:**
```kotlin
package com.wavez.base.billing.di

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingBindings {
    @Binds @Singleton
    abstract fun bindEntitlementRepository(impl: EntitlementRepositoryImpl): EntitlementRepository

    @Binds @Singleton
    abstract fun bindPremiumGate(impl: EntitlementRepositoryImpl): PremiumGate

    @BindsOptionalOf
    abstract fun bindOptionalAdjustIapTracker(): AdjustIapTracker
}

@Module
@InstallIn(SingletonComponent::class)
object BillingModule {
    @Provides @Singleton
    fun provideBillingLibrary(
        @ApplicationContext context: Context,
        adjustTracker: Optional<AdjustIapTracker>,
    ): BillingLibrary = GooglePlayBillingLibrary(context, adjustTracker.orElse(null))
}
```
**Không có xung đột Dagger** với `core/ads/di/AdsModule.kt` (chỉ có `@BindsOptionalOf` cho `PremiumGate` sau Task 1, không bind cứng) — đúng như docstring của `AdsModule` đã dự đoán trước cho `AdServingPolicy`, nay áp dụng cho `PremiumGate`. Xác minh bằng `:app:hiltJavaCompileDebug` xanh.

**`WzBaseApplication.kt`** — thêm (giữ nguyên phần AdFlow/networkMonitor hiện có, `premiumGate`/`loadWhen`/`showWhen` đã đổi tên ở Task 1):
```kotlin
@Inject lateinit var entitlementRepository: EntitlementRepository
@Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

override fun onCreate() {
    super.onCreate()
    networkMonitor.start()
    applicationScope.launch { entitlementRepository.connect() }
    AdFlow.initialize(this) { ... } // không đổi thêm — premiumGate giờ tự resolve ra bản thật từ :billing
}
```
Không cần sửa gì thêm ở phần `premiumGateOptional.orElseGet(::AllowAllPremiumGate)` (đã đổi tên ở Task 1) — `Optional<PremiumGate>` giờ sẽ tự chứa binding thật từ `:core:billing` vì Dagger tự suy ra `Optional<T>` present khi có 1 `@Binds` cụ thể cho `T`.

**`CoreConfigurationModule.kt`** — thêm:
```kotlin
@Provides @Singleton
fun provideBillingProductConfig(): BillingProductConfig = BillingProductConfig(
    premiumProductIds = setOf("showcase_premium_monthly"),
    subs = listOf(BillingProduct("showcase_premium_monthly", BillingProductType.SUBS)),
)
```
(product ID placeholder, giống cách `NetworkConfig.baseUrl = "https://example.invalid/"` đã làm — app thật tự thay bằng product ID cấu hình trên Play Console).

**Verify:** `./gradlew :app:assembleDebug` xanh (biên dịch Hilt component thành công, xác nhận `PremiumGate` resolve không xung đột), `./gradlew build` toàn project.

---

### Task 7: `AdGatedNavigator` crash-guard (I4 — chỉ phần crash, không làm AdGateway seam đầy đủ)

**Files:**
- Modify: `core/ads/src/main/java/com/wavez/base/ads/AdGatedNavigator.kt`
- Modify: `core/ads/src/test/java/com/wavez/base/ads/AdGatedNavigatorTest.kt`

Bọc lời gọi `interstitialForPlacement(placementId)` bằng `runCatching` — nếu ném exception (placement chưa đăng ký trong `AdFlow.initialize{}`), fallback `continueNavigation()` thay vì để exception lan ra crash app:
```kotlin
val interstitial = runCatching { interstitialForPlacement(placementId) }.getOrNull()
if (interstitial == null) {
    continueNavigation()
    return
}
interstitial.show(activity, object : FullScreenCallback { ... })
```

**Test mới:** `interstitialForPlacement` throw `IllegalStateException` (giả lập placement chưa đăng ký) → `navigate()` vẫn gọi `delegate.navigate(target)` đúng 1 lần, không ném exception ra ngoài.

**Verify:** `./gradlew :core:ads:testDebugUnitTest`.

---

### Task 8: Full project verification

- `./gradlew build` (toàn bộ project: compile + lint + unit test tất cả module) xanh.
- `./gradlew :app:hiltJavaCompileDebug` xanh — xác nhận `PremiumGate`/`EntitlementRepository` resolve đúng, không có `[Dagger/DuplicateBindings]` hay `[Dagger/DependencyCycle]`.
- Review toàn nhánh (`superpowers:requesting-code-review`) trước khi merge vào `master`, theo đúng quy trình đã dùng cho 2 plan trước — đặc biệt soát lại `implementation` vs `api` ở `core/billing/build.gradle.kts` và không có business logic nào bị bỏ sót test.

## Xác minh tổng thể

- `:core:billing` build + test xanh, không phụ thuộc `:core:ads` và ngược lại (không có cycle) — chỉ `:app` biết cả 2.
- `WzBaseApplication`'s `loadWhen`/`showWhen` (qua `PremiumGate.isPremiumBlocking()`) giờ thực sự phản ánh `EntitlementState` thật thay vì `AllowAllPremiumGate` giả — xác minh qua unit test `EntitlementRepositoryImplTest`, không qua UI (đã loại khỏi phạm vi, xem "Not covered").
- `AdGatedNavigator` không còn crash khi gọi placement chưa đăng ký — xác minh qua test mới ở Task 7.
- Sau khi merge, cập nhật `docs/PROJECT_STATUS.md` và `docs/superpowers/plans/2026-08-03-master-quality-review-backlog.md` (đánh dấu "`:billing` đã xong", I4 còn phần AdGateway seam đầy đủ).

## Known limitation, chưa xử lý

- **Empty purchase query is ambiguous with "no purchases".** `GooglePlayBillingLibrary.fetchPurchases()` (trong `billing_library`) bỏ qua (discard) `BillingResult` trả về từ `queryPurchasesAsync`, nên một `purchaseRecords`/`PurchasedItem` list rỗng không phân biệt được giữa "user thật sự không sở hữu gì" và "query lỗi tạm thời" (network error, service timeout, service disconnected). `EntitlementRepositoryImpl.applyPurchases()` hiện coi cả hai trường hợp là "not premium" và ghi đè cache `IS_PREMIUM_KEY` — nghĩa là một subscriber đang trả phí có thể bị hạ cấp/thu hồi premium sai khi query lỗi thoáng qua, đè lên chính offline cache vốn được tạo ra để bảo vệ họ khỏi trường hợp này. Cần một task riêng: (1) sửa `billing_library` để không discard `BillingResult` nữa, và (2) quyết định thiết kế fail-open vs fail-closed khi kết quả billing không rõ ràng. Xem comment tại `EntitlementRepositoryImpl.applyPurchases()` trong `core/billing/src/main/java/com/wavez/base/billing/EntitlementRepositoryImpl.kt`.
