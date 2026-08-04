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

    val productId: String = billingProductConfig.premiumProductIds.sorted().first()

    init {
        // The initial connect() runs at app start; if it failed or was still pending (offline
        // launch, no Play Store), state is Unknown and a purchase would silently no-op because
        // product details are empty. Retry connect once when the paywall actually opens.
        viewModelScope.launch {
            if (entitlementRepository.state.value is EntitlementState.Unknown) {
                entitlementRepository.connect()
            }
        }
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
