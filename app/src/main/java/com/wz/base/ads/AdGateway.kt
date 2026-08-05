package com.wz.base.ads

import android.app.Activity
import com.wz.base.ads.AdState
import kotlinx.coroutines.flow.StateFlow

/**
 * Ad seam. Implementations wrap an ad network (here: adflow). The app consumes this interface —
 * never the underlying SDK directly. If ads are disabled (premium or kill-switch), the
 * implementation must not load/show.
 */
interface AdGateway {
    /**
     * Loads the interstitial placement so it is ready to show.
     */
    fun loadInterstitial(placementId: String)

    /**
     * Shows the interstitial if ready; [onClose] is invoked when it is dismissed.
     * No-op when not ready or disabled.
     */
    fun showInterstitial(
        activity: Activity,
        placementId: String,
        onClose: () -> Unit,
    )

    /**
     * State of a placement, for UI (shimmer/visibility).
     */
    fun observeState(placementId: String): StateFlow<AdState>
}

/**
 * Simplified ad lifecycle state exposed to UI. Maps from adflow's `AdState`.
 */
sealed interface AdState {
    data object Idle : AdState

    data object Loading : AdState

    data object Loaded : AdState

    data object Failed : AdState

    data object Showing : AdState
}
