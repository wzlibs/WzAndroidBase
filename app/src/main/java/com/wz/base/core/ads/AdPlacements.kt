package com.wz.base.core.ads

/**
 * Ad placement IDs shared between configuration (`WzBaseApplication.initializeAdFlow`)
 * and consumers (e.g. splash interstitial timing per spec §5.5).
 */
object AdPlacements {
    const val SPLASH_INTERSTITIAL = "splash_interstitial"
    const val NAVIGATION_INTERSTITIAL = "navigation_interstitial"
    const val APP_OPEN = "app_open"
    const val REWARDED = "rewarded"
    const val BANNER = "banner"
    const val NATIVE = "native"
}
