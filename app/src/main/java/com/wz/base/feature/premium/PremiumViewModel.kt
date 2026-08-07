package com.wz.base.feature.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.src.billing_library.model.product.BillingProduct
import com.wz.base.core.billing.BillingRepository
import com.wz.base.core.billing.PurchaseEvent
import com.wz.base.core.billing.StoreProduct
import com.wz.base.core.common.PremiumGate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Backs the purchase screen. Exposes the product catalog from [BillingRepository], connects billing
 * with the configured products, and surfaces purchase outcomes to the UI.
 */
@HiltViewModel
class PremiumViewModel
    @Inject
    constructor(
        private val billingRepository: BillingRepository,
        private val productsConfig: List<BillingProduct>,
        private val premiumGate: PremiumGate,
    ) : ViewModel() {
        val products: StateFlow<List<StoreProduct>> = billingRepository.products

        /**
         * Current premium entitlement, projected from [PremiumGate.observePremium] and seeded from
         * [PremiumGate.isPremiumBlocking]. Google Play (via the gate) is the source of truth.
         */
        val isPremium: StateFlow<Boolean> =
            premiumGate
                .observePremium()
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.Eagerly,
                    initialValue = premiumGate.isPremiumBlocking(),
                )

        private val _message = Channel<PremiumMessage>(Channel.BUFFERED)
        val message: Flow<PremiumMessage> = _message.receiveAsFlow()

        init {
            viewModelScope.launch {
                billingRepository.connect(productsConfig)
            }
            viewModelScope.launch {
                billingRepository.purchaseEvents.collect { event ->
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
            billingRepository.purchase(activity, productId)
        }

        fun restore() {
            viewModelScope.launch {
                val items = billingRepository.restorePurchases()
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
