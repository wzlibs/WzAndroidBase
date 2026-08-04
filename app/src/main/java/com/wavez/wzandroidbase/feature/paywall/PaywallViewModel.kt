package com.wavez.wzandroidbase.feature.paywall

import androidx.lifecycle.viewModelScope
import com.wavez.base.billing.BillingProductConfig
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.billing.EntitlementState
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

data object PaywallClosedEvent : UiEvent
data class PurchaseRequestedEvent(val productId: String) : UiEvent

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val entitlementRepository: EntitlementRepository,
    private val billingProductConfig: BillingProductConfig,
) : BaseViewModel() {

    val state = entitlementRepository.state

    val productId: String = billingProductConfig.premiumProductIds.first()

    init {
        // Auto-close the paywall as soon as the user is premium — whether they opened it already
        // premium or just completed a purchase.
        viewModelScope.launch {
            entitlementRepository.state.collect { current ->
                if (current is EntitlementState.Premium) sendEvent(PaywallClosedEvent)
            }
        }
    }

    fun purchase() = sendEvent(PurchaseRequestedEvent(productId))

    fun restore() {
        viewModelScope.launch { entitlementRepository.restore() }
    }
}
