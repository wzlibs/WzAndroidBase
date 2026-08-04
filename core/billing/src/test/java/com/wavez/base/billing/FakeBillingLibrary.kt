package com.wavez.base.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.BillingQueryResult
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem

/** Controllable [BillingLibrary] test double for [EntitlementRepositoryImplTest]. */
class FakeBillingLibrary : BillingLibrary {

    var connectResult: BillingConnectionResult = BillingConnectionResult.Connected
    var queryResult: BillingQueryResult = BillingQueryResult(productDetails = emptyList(), purchaseRecords = emptyList())
    var restoreResult: List<PurchasedItem> = emptyList()

    var connectCallCount: Int = 0
        private set
    var endConnectionCallCount: Int = 0
        private set

    val queriedProducts: MutableList<List<BillingProduct>> = mutableListOf()
    val purchaseCalls: MutableList<Pair<Activity, String>> = mutableListOf()

    private var listener: ((PurchaseUpdate) -> Unit)? = null

    override fun setPurchaseUpdateListener(listener: ((PurchaseUpdate) -> Unit)?) {
        this.listener = listener
    }

    override suspend fun connect(): BillingConnectionResult {
        connectCallCount += 1
        return connectResult
    }

    override suspend fun queryProductDetailsAndPurchases(products: List<BillingProduct>): BillingQueryResult {
        queriedProducts += products
        return queryResult
    }

    override fun purchase(activity: Activity, productId: String) {
        purchaseCalls += activity to productId
    }

    override suspend fun restorePurchases(): List<PurchasedItem> = restoreResult

    override fun endConnection() {
        endConnectionCallCount += 1
    }

    /** Test hook: simulates the billing SDK invoking the currently registered purchase-update listener. */
    fun triggerPurchaseUpdate(update: PurchaseUpdate) {
        val currentListener = checkNotNull(listener) {
            "No purchase update listener registered — call connect() on the repository first"
        }
        currentListener(update)
    }
}
