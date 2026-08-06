package com.wz.base.core.ads

import com.adflow.core.AdFlow
import com.adflow.core.config.ShowIntervalScope
import com.wz.base.core.remoteconfig.RemoteConfigApplier
import com.wz.base.core.remoteconfig.RemoteConfigStore
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * [RemoteConfigApplier] mapping the four adflow show-interval gap keys from [RemoteConfigStore]
 * onto `AdFlow.updateShowIntervals`. Run on startup (cached values) and again after each fetch.
 */
class ShowIntervalApplier
    @Inject
    constructor() : RemoteConfigApplier {
        override fun apply(store: RemoteConfigStore) {
            AdFlow.updateShowIntervals { applyGaps(gapsFrom(store)) }
        }
    }

/** Reads the four gap keys (milliseconds) into an [AdShowGaps], falling back to adflow defaults. */
internal fun gapsFrom(store: RemoteConfigStore): AdShowGaps =
    AdShowGaps(
        interstitialAfterInterstitial =
            store
                .getLong(
                    AdShowIntervalKeys.INTERSTITIAL_AFTER_INTERSTITIAL,
                    AdShowGaps.DEFAULT_INTERSTITIAL_AFTER_INTERSTITIAL_MS,
                ).milliseconds,
        appOpenAfterAppOpen =
            store
                .getLong(
                    AdShowIntervalKeys.APP_OPEN_AFTER_APP_OPEN,
                    AdShowGaps.DEFAULT_APP_OPEN_AFTER_APP_OPEN_MS,
                ).milliseconds,
        interstitialAfterAppOpen =
            store
                .getLong(
                    AdShowIntervalKeys.INTERSTITIAL_AFTER_APP_OPEN,
                    AdShowGaps.DEFAULT_INTERSTITIAL_AFTER_APP_OPEN_MS,
                ).milliseconds,
        appOpenAfterInterstitial =
            store
                .getLong(
                    AdShowIntervalKeys.APP_OPEN_AFTER_INTERSTITIAL,
                    AdShowGaps.DEFAULT_APP_OPEN_AFTER_INTERSTITIAL_MS,
                ).milliseconds,
    )

/** Writes [gaps] onto an adflow show-interval scope. */
internal fun ShowIntervalScope.applyGaps(gaps: AdShowGaps) {
    interstitialAfterInterstitial = gaps.interstitialAfterInterstitial
    appOpenAfterAppOpen = gaps.appOpenAfterAppOpen
    interstitialAfterAppOpen = gaps.interstitialAfterAppOpen
    appOpenAfterInterstitial = gaps.appOpenAfterInterstitial
}
