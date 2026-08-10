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

    var rewardedShowCalls = 0
    private var rewardedOnReward: (() -> Unit)? = null
    private var rewardedOnClose: (() -> Unit)? = null

    override fun loadRewarded(placementId: String) {
        loads[placementId] = loads.getOrDefault(placementId, 0) + 1
    }

    override fun showRewarded(
        activity: Activity,
        placementId: String,
        onReward: () -> Unit,
        onClose: () -> Unit,
    ) {
        rewardedShowCalls++
        if (state.value == AdState.Loaded) {
            shown = true
            rewardedOnReward = onReward
            rewardedOnClose = onClose
        } else {
            onClose()
        }
    }

    /** Simulates the user watching the rewarded ad to completion, then the ad dismissing. */
    fun earnReward() {
        rewardedOnReward?.invoke()
        rewardedOnReward = null
        rewardedOnClose?.invoke()
        rewardedOnClose = null
    }

    override fun observeState(placementId: String): StateFlow<AdState> = state

    override fun observeRewardedState(placementId: String): StateFlow<AdState> = state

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
        rewardedOnClose?.invoke()
        rewardedOnClose = null
        rewardedOnReward = null
    }
}
