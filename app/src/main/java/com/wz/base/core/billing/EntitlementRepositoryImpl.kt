package com.wz.base.core.billing

import android.app.Activity
import com.src.billing_library.BillingLibrary
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.product.BillingProduct
import com.src.billing_library.model.purchase.PurchaseRecord
import com.src.billing_library.model.purchase.PurchaseUpdate
import com.src.billing_library.model.purchase.PurchasedItem
import com.wz.base.core.common.PremiumGate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Default [EntitlementRepository] backed by [BillingLibrary]. Also implements [PremiumGate]
 * so ads can react to premium state. Premium is defined by any purchased record whose product
 * id is in [BillingProductConfig.premiumProductIds].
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

        private var connected = false

        override suspend fun connect(products: List<BillingProduct>) {
            if (connected) return
            if (billingLibrary.connect() == BillingConnectionResult.Connected) {
                connected = true
                billingLibrary.setPurchaseUpdateListener(::onPurchaseUpdate)
                val query = billingLibrary.queryProductDetailsAndPurchases(products)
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
                is PurchaseUpdate.Succeeded -> applyPurchases(update.purchases.map { it.record })
                PurchaseUpdate.AlreadyOwned -> _state.value = EntitlementState.Premium
                PurchaseUpdate.UserCanceled, PurchaseUpdate.Error -> Unit
            }
        }

        private fun applyPurchases(records: List<PurchaseRecord>) {
            val premium =
                records.any { record ->
                    record.isPurchased && config.premiumProductIds.contains(record.productId)
                }
            _state.value = if (premium) EntitlementState.Premium else EntitlementState.Free
        }
    }
