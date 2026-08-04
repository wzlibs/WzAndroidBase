package com.wavez.base.testing

import android.app.Activity
import com.src.billing_library.model.connection.BillingConnectionResult
import com.src.billing_library.model.purchase.PurchasedItem
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.billing.EntitlementState
import kotlinx.coroutines.flow.MutableStateFlow

/** Controllable [EntitlementRepository] test double for consumers of `:core:billing`. */
class FakeEntitlementRepository : EntitlementRepository {

    /**
     * Exposed as a [MutableStateFlow] (not just [kotlinx.coroutines.flow.StateFlow]) so tests can
     * drive [state] directly, e.g. `fakeEntitlementRepository.state.value = EntitlementState.Premium()`,
     * without going through [connect]/[restore]/the purchase-update listener.
     */
    override val state: MutableStateFlow<EntitlementState> = MutableStateFlow(EntitlementState.Unknown)

    /** Result returned by the next call(s) to [connect]. */
    var connectResult: BillingConnectionResult = BillingConnectionResult.Connected

    /** Result returned by the next call(s) to [restore]. */
    var restoreResult: List<PurchasedItem> = emptyList()

    var connectCallCount: Int = 0
        private set

    var restoreCallCount: Int = 0
        private set

    private val _purchaseCalls = mutableListOf<Pair<Activity, String>>()
    val purchaseCalls: List<Pair<Activity, String>> get() = _purchaseCalls

    override suspend fun connect(): BillingConnectionResult {
        connectCallCount += 1
        return connectResult
    }

    override fun purchase(activity: Activity, productId: String) {
        _purchaseCalls += activity to productId
    }

    override suspend fun restore(): List<PurchasedItem> {
        restoreCallCount += 1
        return restoreResult
    }
}
