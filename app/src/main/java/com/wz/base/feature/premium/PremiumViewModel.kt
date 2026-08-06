package com.wz.base.feature.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.billing.BillingProductConfig
import com.wz.base.core.billing.EntitlementRepository
import com.wz.base.core.billing.EntitlementState
import com.wz.base.core.billing.PurchaseEvent
import com.wz.base.core.billing.StoreProduct
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Backs the purchase screen. Exposes the product catalog + entitlement from
 * [EntitlementRepository], connects billing with the configured products, and surfaces purchase
 * outcomes to the UI.
 */
@HiltViewModel
class PremiumViewModel
    @Inject
    constructor(
        private val entitlementRepository: EntitlementRepository,
        private val config: BillingProductConfig,
    ) : ViewModel() {
        val products: StateFlow<List<StoreProduct>> = entitlementRepository.products

        val state: StateFlow<EntitlementState> = entitlementRepository.state

        private val _message = Channel<PremiumMessage>(Channel.BUFFERED)
        val message: Flow<PremiumMessage> = _message.receiveAsFlow()

        init {
            viewModelScope.launch {
                entitlementRepository.connect(config.products)
            }
            viewModelScope.launch {
                entitlementRepository.purchaseEvents.collect { event ->
                    when (event) {
                        is PurchaseEvent.Succeeded -> _message.send(PremiumMessage.PurchaseSucceeded)
                        PurchaseEvent.UserCanceled -> _message.send(PremiumMessage.PurchaseCanceled)
                        PurchaseEvent.Error -> _message.send(PremiumMessage.PurchaseError)
                    }
                }
            }
        }

        fun buy(
            activity: Activity,
            productId: String,
        ) {
            entitlementRepository.purchase(activity, productId)
        }

        fun restore() {
            viewModelScope.launch {
                val items = entitlementRepository.restorePurchases()
                _message.send(if (items.isEmpty()) PremiumMessage.RestoreEmpty else PremiumMessage.RestoreSucceeded)
            }
        }
    }

/**
 * One-shot user feedback shown as a snackbar on the purchase screen.
 */
sealed interface PremiumMessage {
    data object PurchaseSucceeded : PremiumMessage

    data object PurchaseCanceled : PremiumMessage

    data object PurchaseError : PremiumMessage

    data object RestoreSucceeded : PremiumMessage

    data object RestoreEmpty : PremiumMessage
}
