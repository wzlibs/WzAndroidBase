package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.BillingQueryResult
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductDetail
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem

/**
 * Test double for [BillingLibrary] with configurable behavior.
 */
class FakeBillingLibrary(
    private val connectResult: BillingConnectionResult = BillingConnectionResult.Connected,
    private val purchaseRecords: List<PurchaseRecord> = emptyList(),
    private val productDetails: List<BillingProductDetail> = emptyList(),
) : BillingLibrary {
    var lastListener: ((PurchaseUpdate) -> Unit)? = null
    val purchaseCalls = mutableListOf<String>()
    var connected = false

    override fun setPurchaseUpdateListener(listener: ((PurchaseUpdate) -> Unit)?) {
        lastListener = listener
    }

    override suspend fun connect(): BillingConnectionResult {
        connected = connectResult == BillingConnectionResult.Connected
        return connectResult
    }

    override suspend fun queryProductDetailsAndPurchases(products: List<BillingProduct>): BillingQueryResult =
        BillingQueryResult(
            productDetails = productDetails,
            purchaseRecords = purchaseRecords,
        )

    override fun purchase(
        activity: Activity,
        productId: String,
    ) {
        purchaseCalls.add(productId)
    }

    override suspend fun restorePurchases(): List<PurchasedItem> = purchaseRecords.map { PurchasedItem(it, null) }

    override fun endConnection() {
        connected = false
    }
}

fun purchasedRecord(
    productId: String,
    isPurchased: Boolean = true,
): PurchaseRecord =
    PurchaseRecord(
        productId = productId,
        purchaseToken = "token-$productId",
        purchaseTime = 0L,
        orderId = "order-$productId",
        isPurchased = isPurchased,
        isAcknowledged = true,
    )
