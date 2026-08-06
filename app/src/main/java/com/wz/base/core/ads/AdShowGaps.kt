package com.wz.base.core.ads

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * The four adflow show-interval gaps, defaulting to adflow's built-in values
 * (interstitial 30s / app-open 30s / cross-type 6s).
 */
data class AdShowGaps(
    val interstitialAfterInterstitial: Duration = DEFAULT_INTERSTITIAL_AFTER_INTERSTITIAL,
    val appOpenAfterAppOpen: Duration = DEFAULT_APP_OPEN_AFTER_APP_OPEN,
    val interstitialAfterAppOpen: Duration = DEFAULT_INTERSTITIAL_AFTER_APP_OPEN,
    val appOpenAfterInterstitial: Duration = DEFAULT_APP_OPEN_AFTER_INTERSTITIAL,
) {
    companion object {
        const val DEFAULT_INTERSTITIAL_AFTER_INTERSTITIAL_MS = 30_000L
        const val DEFAULT_APP_OPEN_AFTER_APP_OPEN_MS = 30_000L
        const val DEFAULT_INTERSTITIAL_AFTER_APP_OPEN_MS = 6_000L
        const val DEFAULT_APP_OPEN_AFTER_INTERSTITIAL_MS = 6_000L

        val DEFAULT_INTERSTITIAL_AFTER_INTERSTITIAL: Duration = DEFAULT_INTERSTITIAL_AFTER_INTERSTITIAL_MS.milliseconds
        val DEFAULT_APP_OPEN_AFTER_APP_OPEN: Duration = DEFAULT_APP_OPEN_AFTER_APP_OPEN_MS.milliseconds
        val DEFAULT_INTERSTITIAL_AFTER_APP_OPEN: Duration = DEFAULT_INTERSTITIAL_AFTER_APP_OPEN_MS.milliseconds
        val DEFAULT_APP_OPEN_AFTER_INTERSTITIAL: Duration = DEFAULT_APP_OPEN_AFTER_INTERSTITIAL_MS.milliseconds
    }
}
