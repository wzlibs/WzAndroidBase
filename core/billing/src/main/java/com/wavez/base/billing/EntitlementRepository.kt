package com.wavez.base.billing

import android.app.Activity
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.flow.StateFlow

/**
 * App-facing entitlement source of truth, built on top of [com.src.billing_library.BillingLibrary].
 *
 * Wraps the raw billing SDK connection/query/restore calls and exposes a single [state] the rest
 * of the app can observe to know whether the current user is premium.
 */
interface EntitlementRepository {

    /** Current, observable entitlement state. Starts as [EntitlementState.Unknown]. */
    val state: StateFlow<EntitlementState>

    /** Connects to the billing service and refreshes [state] from the live purchase records. */
    suspend fun connect(): BillingConnectionResult

    /**
     * Launches the purchase flow for [productId] on [activity].
     *
     * Not `suspend`: the underlying `BillingLibrary.purchase()` isn't suspend either — its result
     * arrives asynchronously via the purchase-update listener, not as a return value. Marking this
     * `suspend` here would suggest callers can await a result, which they can't; observe [state]
     * (or the listener-driven update) instead.
     */
    fun purchase(activity: Activity, productId: String)

    /** Restores past purchases from the billing service and refreshes [state] from them. */
    suspend fun restore(): List<PurchasedItem>
}
