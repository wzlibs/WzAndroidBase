package com.wz.base.core.ads

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

interface AdGateway {
    fun loadInterstitial(placementId: String)

    fun showInterstitial(
        activity: Activity,
        placementId: String,
        onClose: () -> Unit,
    )

    fun loadAppOpen(placementId: String)

    fun showAppOpen(
        activity: Activity,
        placementId: String,
        onClose: () -> Unit,
    )

    fun loadRewarded(placementId: String)

    fun showRewarded(
        activity: Activity,
        placementId: String,
        onReward: () -> Unit,
        onClose: () -> Unit,
    )

    fun observeState(placementId: String): StateFlow<AdState>

    /**
     * State of a rewarded placement. Separate from [observeState] (which is interstitial-only)
     * because adflow looks placements up by type.
     */
    fun observeRewardedState(placementId: String): StateFlow<AdState>

    fun requestConsentIfNeeded(
        activity: Activity,
        onComplete: () -> Unit = {},
    )
}
