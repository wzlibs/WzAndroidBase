package com.wz.base.feature.splash

import android.app.Activity
import com.wz.base.core.ads.AdGateway
import com.wz.base.core.ads.AdState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Test double for [AdGateway] driven by a mutable state flow.
 */
class FakeAdGateway(
    initialState: AdState = AdState.Idle,
) : AdGateway {
    val state = MutableStateFlow(initialState)
    val loads = mutableMapOf<String, Int>()
    var showCalls = 0
    var appOpenShowCalls = 0
    var shown = false
    private var onCloseCallback: (() -> Unit)? = null

    override fun loadInterstitial(placementId: String) {
        loads[placementId] = loads.getOrDefault(placementId, 0) + 1
    }

    fun loadCalls(placementId: String): Int = loads.getOrDefault(placementId, 0)

    override fun showInterstitial(
        activity: Activity,
        placementId: String,
        onClose: () -> Unit,
    ) {
        showCalls++
        if (state.value == AdState.Loaded) {
            shown = true
            onCloseCallback = onClose
        } else {
            onClose()
        }
    }

    override fun loadAppOpen(placementId: String) {
        loads[placementId] = loads.getOrDefault(placementId, 0) + 1
    }

    override fun showAppOpen(
        activity: Activity,
        placementId: String,
        onClose: () -> Unit,
    ) {
        appOpenShowCalls++
        onClose()
    }

    override fun observeState(placementId: String): StateFlow<AdState> = state

    var consentRequestCalls = 0

    override fun requestConsentIfNeeded(
        activity: Activity,
        onComplete: () -> Unit,
    ) {
        consentRequestCalls++
        onComplete()
    }

    /** Simulates the user dismissing a shown ad. */
    fun dismiss() {
        onCloseCallback?.invoke()
        onCloseCallback = null
    }
}
