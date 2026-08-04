package com.wavez.base.billing

import android.app.Activity
import androidx.datastore.preferences.core.booleanPreferencesKey
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import com.wavez.base.common.DispatcherProvider
import com.wavez.base.common.Logger
import com.wavez.base.common.PremiumGate
import com.wavez.base.datastore.PreferencesStore
import javax.inject.Inject
import kotlinx.coroutines.CoroutineExceptionHandler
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
 * This is a narrower need than the app-wide `@ApplicationScope` (`:core:common`, used by
 * `WzBaseApplication.onCreate()`): it exists purely to give the listener callback somewhere to
 * launch a coroutine from, and it is never exposed outside this class.
 */
class EntitlementRepositoryImpl @Inject constructor(
    private val billingLibrary: BillingLibrary,
    private val config: BillingProductConfig,
    private val preferencesStore: PreferencesStore,
    private val dispatcherProvider: DispatcherProvider,
    private val logger: Logger,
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
    private val listenerScope = CoroutineScope(
        SupervisorJob() + dispatcherProvider.default + CoroutineExceptionHandler { _, throwable ->
            // SupervisorJob() only stops sibling cancellation on uncaught failures in child
            // coroutines — it does NOT swallow exceptions. Without this handler, an uncaught
            // throwable (e.g. IOException from PreferencesStore.set() inside applyPurchases) would
            // propagate to the thread's default handler and crash the process. Log instead.
            logger.e(TAG, "Uncaught exception in listenerScope", throwable)
        },
    )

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
        // KNOWN LIMITATION: `billing_library` (`GooglePlayBillingLibrary.fetchPurchases()`) discards
        // the `BillingResult` returned by `queryPurchasesAsync`, so an empty `records` list here is
        // ambiguous between two very different situations: "the user genuinely owns nothing" and "the
        // query failed (network error, service timeout, service disconnected) and returned nothing".
        // We currently treat both the same way — as "not premium" — which means a transient query
        // failure will incorrectly downgrade/revoke a paying subscriber's cached premium state below,
        // overwriting the very offline cache that exists to protect them from exactly this kind of
        // failure. Fixing this needs an upstream change to `billing_library` to stop discarding
        // `BillingResult` plus a deliberate fail-open-vs-fail-closed design decision; both are left for
        // a follow-up task (see "Known limitation" in
        // docs/superpowers/plans/2026-08-04-billing-and-premiumgate.md) rather than bolted on here.
        val isPremium = records.any { it.isPurchased && it.productId in config.premiumProductIds }
        cachedIsPremium = isPremium
        _state.value = if (isPremium) EntitlementState.Premium() else EntitlementState.Free
        preferencesStore.set(IS_PREMIUM_KEY, isPremium)
    }

    private companion object {
        const val TAG = "EntitlementRepositoryImpl"
        val IS_PREMIUM_KEY = booleanPreferencesKey("billing_is_premium_cached")
    }
}
