package com.wz.base.core.ads

import android.app.Activity
import com.adflow.core.AdFlow
import com.adflow.core.fullscreen.FullScreenCallback
import com.adflow.core.rewarded.RewardItem
import com.adflow.core.rewarded.RewardedAdCallback
import com.wz.base.core.common.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Optional
import javax.inject.Inject
import javax.inject.Singleton
import com.adflow.core.AdState as AdFlowState

/**
 * [AdGateway] backed by adflow. Placements are registered once via [initialize] (called by the
 * app on startup); [AdServeGate] (if bound) gates every load/show — the ads module doesn't know
 * or care *why* it's blocked.
 */
@Singleton
class AdFlowGateway
    @Inject
    constructor(
        private val serveGate: Optional<AdServeGate>,
        @param:ApplicationScope private val scope: CoroutineScope,
    ) : AdGateway {
        override fun loadInterstitial(placementId: String) {
            if (!shouldServe()) return
            AdFlow.interstitial(placementId).load()
        }

        override fun showInterstitial(
            activity: Activity,
            placementId: String,
            onClose: () -> Unit,
        ) {
            if (!shouldServe()) {
                onClose()
                return
            }
            AdFlow.interstitial(placementId).run {
                if (canShow) {
                    show(
                        activity,
                        object : FullScreenCallback {
                            override fun onAdDismissed() {
                                onClose()
                            }
                        },
                    )
                } else {
                    // Not showable (not loaded, within show-interval gap, expired, ...) — treat as
                    // "nothing to show" so the caller can proceed.
                    onClose()
                }
            }
        }

        override fun loadAppOpen(placementId: String) {
            if (!shouldServe()) return
            AdFlow.appOpen(placementId).load()
        }

        override fun showAppOpen(
            activity: Activity,
            placementId: String,
            onClose: () -> Unit,
        ) {
            if (!shouldServe()) {
                onClose()
                return
            }
            AdFlow.appOpen(placementId).run {
                if (canShow) {
                    show(
                        activity,
                        object : FullScreenCallback {
                            override fun onAdDismissed() {
                                onClose()
                            }
                        },
                    )
                } else {
                    onClose()
                }
            }
        }

        override fun loadRewarded(placementId: String) {
            if (!shouldServe()) return
            AdFlow.rewarded(placementId).load()
        }

        override fun showRewarded(
            activity: Activity,
            placementId: String,
            onReward: () -> Unit,
            onClose: () -> Unit,
        ) {
            if (!shouldServe()) {
                onClose()
                return
            }
            AdFlow.rewarded(placementId).run {
                if (canShow) {
                    show(
                        activity,
                        object : RewardedAdCallback {
                            override fun onUserEarnedReward(reward: RewardItem) {
                                onReward()
                            }

                            override fun onAdDismissed() {
                                onClose()
                            }
                        },
                    )
                } else {
                    // Not showable (not loaded, within show-interval gap, expired, ...) — no
                    // reward is granted, the caller just learns the ad closed.
                    onClose()
                }
            }
        }

        override fun observeState(placementId: String): StateFlow<AdState> =
            AdFlow
                .interstitial(placementId)
                .state
                .map { it.toAdState() }
                .stateIn(scope, SharingStarted.Eagerly, AdState.Idle)

        override fun observeRewardedState(placementId: String): StateFlow<AdState> =
            AdFlow
                .rewarded(placementId)
                .state
                .map { it.toAdState() }
                .stateIn(scope, SharingStarted.Eagerly, AdState.Idle)

        override fun requestConsentIfNeeded(
            activity: Activity,
            onComplete: () -> Unit,
        ) {
            AdFlow.consent.requestIfNeeded(activity) { onComplete() }
        }

        internal fun shouldServe(): Boolean = serveGate.map(AdServeGate::isAdsEnabled).orElse(true)

        private fun AdFlowState.toAdState(): AdState =
            when (this) {
                is AdFlowState.Loading -> AdState.Loading
                is AdFlowState.Loaded -> AdState.Loaded
                is AdFlowState.Failed -> AdState.Failed
                AdFlowState.Showing -> AdState.Showing
                AdFlowState.Idle -> AdState.Idle
            }
    }
