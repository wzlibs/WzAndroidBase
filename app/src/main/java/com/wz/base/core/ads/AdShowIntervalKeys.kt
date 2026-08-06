package com.wz.base.core.ads

/**
 * Remote Config keys for adflow's show-interval gaps. Values are millisecond strings; add them on
 * the Firebase Remote Config console (e.g. under defaults) with the same names.
 */
object AdShowIntervalKeys {
    const val INTERSTITIAL_AFTER_INTERSTITIAL = "ad_gap_interstitial_after_interstitial"
    const val APP_OPEN_AFTER_APP_OPEN = "ad_gap_app_open_after_app_open"
    const val INTERSTITIAL_AFTER_APP_OPEN = "ad_gap_interstitial_after_app_open"
    const val APP_OPEN_AFTER_INTERSTITIAL = "ad_gap_app_open_after_interstitial"
}
