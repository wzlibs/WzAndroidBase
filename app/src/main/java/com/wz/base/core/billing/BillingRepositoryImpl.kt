package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductDetail
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default [BillingRepository] backed by [BillingLibrary]. Exposes the product catalog (details +
 * ownership) so a store screen can render prices and buy buttons.
 */
@Singleton
class BillingRepositoryImpl
    @Inject
    constructor(
        private val billingLibrary: BillingLibrary,
    ) : BillingRepository {
        private val _products = MutableStateFlow<List<StoreProduct>>(emptyList())
        override val products: StateFlow<List<StoreProduct>> = _products.asStateFlow()

        private val _purchaseEvents = MutableSharedFlow<PurchaseEvent>(extraBufferCapacity = 8)
        override val purchaseEvents: Flow<PurchaseEvent> = _purchaseEvents.asSharedFlow()

        private var connected = false
        private var catalog: List<BillingProduct> = emptyList()
        private val detailsById = mutableMapOf<String, BillingProductDetail>()

        override suspend fun connect(products: List<BillingProduct>) {
            if (connected) return
            if (billingLibrary.connect() == BillingConnectionResult.Connected) {
                connected = true
                catalog = products
                billingLibrary.setPurchaseUpdateListener(::onPurchaseUpdate)
                val query = billingLibrary.queryProductDetailsAndPurchases(products)
                query.productDetails.forEach { detailsById[it.productId] = it }
                applyPurchases(query.purchaseRecords)
            }
        }

        override fun purchase(
            activity: Activity,
            productId: String,
        ) {
            if (connected) {
                billingLibrary.purchase(activity, productId)
            }
        }

        override suspend fun restorePurchases(): List<PurchasedItem> =
            billingLibrary.restorePurchases().also { items ->
                applyPurchases(items.map { it.record })
            }

        override fun disconnect() {
            if (connected) {
                billingLibrary.endConnection()
                connected = false
            }
        }

        private fun onPurchaseUpdate(update: PurchaseUpdate) {
            when (update) {
                is PurchaseUpdate.Succeeded -> {
                    applyPurchases(update.purchases.map { it.record })
                    _purchaseEvents.tryEmit(PurchaseEvent.Succeeded(update.purchases.map { it.record.productId }))
                }

                PurchaseUpdate.AlreadyOwned -> Unit
                PurchaseUpdate.UserCanceled -> _purchaseEvents.tryEmit(PurchaseEvent.UserCanceled)
                PurchaseUpdate.Error -> _purchaseEvents.tryEmit(PurchaseEvent.Error)
            }
        }

        private fun applyPurchases(records: List<PurchaseRecord>) {
            val purchasedIds =
                records
                    .filter { it.isPurchased }
                    .mapTo(mutableSetOf()) { it.productId }
            _products.value =
                catalog.map { product ->
                    StoreProduct(
                        product = product,
                        detail = detailsById[product.productId],
                        owned = product.productId in purchasedIds,
                    )
                }
        }
    }
