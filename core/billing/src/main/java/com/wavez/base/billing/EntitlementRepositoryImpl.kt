package com.wavez.base.billing

import android.app.Activity
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import com.wavez.base.common.DispatcherProvider
import com.wavez.base.common.PremiumGate
import com.wavez.base.datastore.PreferencesStore
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Default [EntitlementRepository], backed by [BillingLibrary] and persisted through
 * [PreferencesStore].
 *
 * `BillingLibrary.setPurchaseUpdateListener` delivers live purchase events through a plain,
 * non-suspend callback — it is not tied to any coroutine scope of its own. To bridge that callback
 * into the suspend [applyPurchases]/[refreshEntitlement] logic, this class builds its own private
 * [CoroutineScope] from the injected [DispatcherProvider] (`SupervisorJob() + dispatcherProvider.default`).
 * This is a narrower need than an app-wide `@ApplicationScope` (added in a later task for
 * `WzBaseApplication.onCreate()`): it exists purely to give the listener callback somewhere to
 * launch a coroutine from, and it is never exposed outside this class.
 */
class EntitlementRepositoryImpl @Inject constructor(
    private val billingLibrary: BillingLibrary,
    private val config: BillingProductConfig,
    private val preferencesStore: PreferencesStore,
    private val dispatcherProvider: DispatcherProvider,
) : EntitlementRepository, PremiumGate {

    private val _state = MutableStateFlow<EntitlementState>(EntitlementState.Unknown)
    override val state: StateFlow<EntitlementState> = _state.asStateFlow()

    /**
     * Last known premium flag, readable synchronously (no suspend) for callers that need an
     * entitlement answer before/without awaiting [connect]. Kept in sync with [state] and with
     * the persisted [IS_PREMIUM_KEY] value.
     */
    @Volatile
    private var cachedIsPremium: Boolean = false

    /** Bridges the non-suspend [BillingLibrary.setPurchaseUpdateListener] callback into suspend code. */
    private val listenerScope = CoroutineScope(SupervisorJob() + dispatcherProvider.default)

    override suspend fun connect(): BillingConnectionResult {
        cachedIsPremium = preferencesStore.observe(IS_PREMIUM_KEY, false).first()
        _state.value = if (cachedIsPremium) EntitlementState.Premium() else EntitlementState.Unknown
        billingLibrary.setPurchaseUpdateListener(::onPurchaseUpdate)
        val result = billingLibrary.connect()
        if (result is BillingConnectionResult.Connected) refreshEntitlement()
        return result
    }

    override fun purchase(activity: Activity, productId: String) {
        billingLibrary.purchase(activity, productId)
    }

    override suspend fun restore(): List<PurchasedItem> {
        val restored = billingLibrary.restorePurchases()
        applyPurchases(restored.map { it.record })
        return restored
    }

    override fun isPremiumBlocking(): Boolean = cachedIsPremium

    private fun onPurchaseUpdate(update: PurchaseUpdate) {
        if (update is PurchaseUpdate.Succeeded) {
            listenerScope.launch { applyPurchases(update.purchases.map { it.record }) }
        }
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
