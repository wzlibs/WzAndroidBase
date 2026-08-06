package com.wz.base.core.ads

import com.adflow.core.config.ShowIntervalScope
import com.wz.base.core.remoteconfig.FakeRemoteConfigStore
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class ShowIntervalApplierTest {
    private class FakeShowIntervalScope : ShowIntervalScope {
        override var interstitialAfterInterstitial: Duration = Duration.ZERO
        override var appOpenAfterAppOpen: Duration = Duration.ZERO
        override var interstitialAfterAppOpen: Duration = Duration.ZERO
        override var appOpenAfterInterstitial: Duration = Duration.ZERO
    }

    @Test
    fun `maps configured gap keys to all four fields`() {
        val store =
            FakeRemoteConfigStore(
                mapOf(
                    AdShowIntervalKeys.INTERSTITIAL_AFTER_INTERSTITIAL to "10000",
                    AdShowIntervalKeys.APP_OPEN_AFTER_APP_OPEN to "20000",
                    AdShowIntervalKeys.INTERSTITIAL_AFTER_APP_OPEN to "30000",
                    AdShowIntervalKeys.APP_OPEN_AFTER_INTERSTITIAL to "40000",
                ),
            )

        val gaps = gapsFrom(store)

        assertEquals(10.seconds, gaps.interstitialAfterInterstitial)
        assertEquals(20.seconds, gaps.appOpenAfterAppOpen)
        assertEquals(30.seconds, gaps.interstitialAfterAppOpen)
        assertEquals(40.seconds, gaps.appOpenAfterInterstitial)
    }

    @Test
    fun `falls back to adflow defaults for missing keys`() {
        val gaps = gapsFrom(FakeRemoteConfigStore())

        assertEquals(30.seconds, gaps.interstitialAfterInterstitial)
        assertEquals(30.seconds, gaps.appOpenAfterAppOpen)
        assertEquals(6.seconds, gaps.interstitialAfterAppOpen)
        assertEquals(6.seconds, gaps.appOpenAfterInterstitial)
    }

    @Test
    fun `applyGaps writes values onto scope`() {
        val gaps = AdShowGaps(1.seconds, 2.seconds, 3.seconds, 4.seconds)

        val scope = FakeShowIntervalScope()
        scope.applyGaps(gaps)

        assertEquals(gaps.interstitialAfterInterstitial, scope.interstitialAfterInterstitial)
        assertEquals(gaps.appOpenAfterAppOpen, scope.appOpenAfterAppOpen)
        assertEquals(gaps.interstitialAfterAppOpen, scope.interstitialAfterAppOpen)
        assertEquals(gaps.appOpenAfterInterstitial, scope.appOpenAfterInterstitial)
    }
}
