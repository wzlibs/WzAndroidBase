package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.flow.Flow

/**
 * Billing repository seam. Wraps `billing_library` (never BillingClient directly).
 * Exposes the current entitlement and purchase/restore operations.
 */
interface EntitlementRepository {
    /**
     * Current entitlement state. Starts [EntitlementState.Unknown] until the first query completes.
     */
    val state: Flow<EntitlementState>

    /**
     * Connects to the billing service and queries products + purchases.
     */
    suspend fun connect(products: List<BillingProduct>)

    /**
     * Launches the purchase flow for [productId].
     */
    fun purchase(
        activity: Activity,
        productId: String,
    )

    /**
     * Restores purchases (returns the restored items).
     */
    suspend fun restorePurchases(): List<PurchasedItem>

    /**
     * Ends the billing connection (app shutdown).
     */
    fun disconnect()
}
