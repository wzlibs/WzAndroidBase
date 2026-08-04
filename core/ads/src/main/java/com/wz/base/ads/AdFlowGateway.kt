package com.wz.base.ads

import android.app.Activity
import com.adflow.core.AdFlow
import com.adflow.core.fullscreen.FullScreenCallback
import com.wz.base.common.AllowAllPremiumGate
import com.wz.base.common.ApplicationScope
import com.wz.base.common.PremiumGate
import com.wz.base.remoteconfig.RemoteConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking
import java.util.Optional
import javax.inject.Inject
import javax.inject.Singleton
import com.adflow.core.AdState as AdFlowState

/**
 * [AdGateway] backed by adflow. Placements are registered once via [initialize] (called by the
 * app on startup); the kill-switch ([RemoteConfig.ads_enabled]) and [PremiumGate] gate every
 * load/show.
 */
@Singleton
class AdFlowGateway
    @Inject
    constructor(
        private val premiumGate: Optional<PremiumGate>,
        private val remoteConfig: Optional<RemoteConfig>,
        @ApplicationScope private val scope: CoroutineScope,
    ) : AdGateway {
        private val effectivePremiumGate: PremiumGate
            get() = premiumGate.orElse(AllowAllPremiumGate())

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
                if (isReady) {
                    show(
                        activity,
                        object : FullScreenCallback {
                            override fun onAdDismissed() {
                                onClose()
                            }
                        },
                    )
                } else {
                    // Not ready (race) — treat as "nothing to show" so the caller can proceed.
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

        private fun shouldServe(): Boolean {
            val remoteEnabled =
                remoteConfig
                    .orElse(null)
                    ?.let {
                        runCatching { runBlocking { it.getBoolean(ADS_ENABLED_KEY, true) } }
                            .getOrDefault(true)
                    }
                    ?: true
            val premium = effectivePremiumGate.isPremiumBlocking()
            return shouldServeInternal(remoteEnabled, premium)
        }

        internal fun shouldServeInternal(
            remoteEnabled: Boolean,
            premium: Boolean,
        ): Boolean = remoteEnabled && !premium

        private fun AdFlowState.toAdState(): AdState =
            when (this) {
                is AdFlowState.Loading -> AdState.Loading
                is AdFlowState.Loaded -> AdState.Loaded
                is AdFlowState.Failed -> AdState.Failed
                AdFlowState.Showing -> AdState.Showing
                AdFlowState.Idle -> AdState.Idle
            }

        private companion object {
            const val ADS_ENABLED_KEY = "ads_enabled"
        }
    }
