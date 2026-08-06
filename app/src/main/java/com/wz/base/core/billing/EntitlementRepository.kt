package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductDetail
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/**
 * Billing repository seam. Wraps `billing_library` (never BillingClient directly).
 * Exposes the current entitlement, the purchasable product catalog, and purchase operations.
 */
interface EntitlementRepository {
    /**
     * Current entitlement state. Starts [EntitlementState.Unknown] until the first query completes.
     */
    val state: StateFlow<EntitlementState>

    /**
     * The configured product catalog with live price/ownership info, in config order. [StoreProduct.detail]
     * is null until the billing query returns details for that product id.
     */
    val products: StateFlow<List<StoreProduct>>

    /**
     * One-shot outcomes of launched purchases, for UI feedback (success, cancel, error).
     */
    val purchaseEvents: Flow<PurchaseEvent>

    /**
     * Connects to the billing service and queries [products] + purchases.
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

/**
 * A purchasable item shown on the store screen.
 */
data class StoreProduct(
    val product: BillingProduct,
    val detail: BillingProductDetail?,
    val owned: Boolean,
)

/**
 * Outcome of a launched purchase, surfaced to the UI.
 */
sealed interface PurchaseEvent {
    data class Succeeded(val productIds: List<String>) : PurchaseEvent

    data object UserCanceled : PurchaseEvent

    data object Error : PurchaseEvent
}
