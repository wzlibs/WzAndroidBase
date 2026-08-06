package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.product.BillingProductDetail
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import com.wz.base.core.common.PremiumGate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default [EntitlementRepository] backed by [BillingLibrary]. Also implements [PremiumGate]
 * so ads can react to premium state. Premium is defined by any purchased record whose product
 * id is in [BillingProductConfig.premiumProductIds]. Exposes the product catalog (details +
 * ownership) so a store screen can render prices and buy buttons.
 */
@Singleton
class EntitlementRepositoryImpl
    @Inject
    constructor(
        private val billingLibrary: BillingLibrary,
        private val config: BillingProductConfig,
    ) : EntitlementRepository,
        PremiumGate {
        private val _state = MutableStateFlow<EntitlementState>(EntitlementState.Unknown)
        override val state: StateFlow<EntitlementState> = _state.asStateFlow()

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
            } else {
                _state.value = EntitlementState.Unknown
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

        override fun isPremiumBlocking(): Boolean = _state.value == EntitlementState.Premium

        override fun observePremium(): Flow<Boolean> = _state.asStateFlow().map { it == EntitlementState.Premium }

        private fun onPurchaseUpdate(update: PurchaseUpdate) {
            when (update) {
                is PurchaseUpdate.Succeeded -> {
                    applyPurchases(update.purchases.map { it.record })
                    _purchaseEvents.tryEmit(PurchaseEvent.Succeeded(update.purchases.map { it.record.productId }))
                }

                PurchaseUpdate.AlreadyOwned -> _state.value = EntitlementState.Premium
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
            val premium =
                records.any { record ->
                    record.isPurchased && config.premiumProductIds.contains(record.productId)
                }
            _state.value = if (premium) EntitlementState.Premium else EntitlementState.Free
        }
    }
