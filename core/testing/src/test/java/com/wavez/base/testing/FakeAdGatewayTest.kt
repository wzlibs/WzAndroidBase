package com.wavez.base.testing

import android.app.Activity
import com.adflow.core.AdState
import com.adflow.core.BlockReason
import com.adflow.core.fullscreen.FullScreenCallback
import com.adflow.core.rewarded.RewardItem
import com.adflow.core.rewarded.RewardedAdCallback
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeAdGatewayTest {

    @Test
    fun `each format returns its configured controller and records the placementId`() {
        val gateway = FakeAdGateway()
        val interstitial = FakeInterstitialAd()
        val rewarded = FakeRewardedAd()
        val appOpen = FakeAppOpenAd()
        val banner = FakeBannerAdController()
        val native = FakeNativeAdController()
        gateway.interstitialResult = interstitial
        gateway.rewardedResult = rewarded
        gateway.appOpenResult = appOpen
        gateway.bannerResult = banner
        gateway.nativeResult = native

        assertSame(interstitial, gateway.interstitial("i"))
        assertSame(rewarded, gateway.rewarded("r"))
        assertSame(appOpen, gateway.appOpen("a"))
        assertSame(banner, gateway.banner("b"))
        assertSame(native, gateway.native("n"))

        assertEquals(listOf("i"), gateway.interstitialRequests)
        assertEquals(listOf("r"), gateway.rewardedRequests)
        assertEquals(listOf("a"), gateway.appOpenRequests)
        assertEquals(listOf("b"), gateway.bannerRequests)
        assertEquals(listOf("n"), gateway.nativeRequests)
    }

    @Test
    fun `interstitial show captures activity and callback and can simulate dismissal`() {
        val ad = FakeInterstitialAd()
        val gateway = FakeAdGateway()
        gateway.interstitialResult = ad
        val activity = Activity()

        gateway.interstitial("i").show(activity, FullScreenCallback.EMPTY)

        assertEquals(activity, ad.lastShownActivity)
        ad.simulateBlocked(BlockReason.STILL_LOADING)
        ad.simulateDismissed()
    }

    @Test
    fun `rewarded ad can simulate earning a reward`() {
        val ad = FakeRewardedAd()
        val gateway = FakeAdGateway()
        gateway.rewardedResult = ad
        var earned: RewardItem? = null

        gateway.rewarded("r").show(Activity(), object : RewardedAdCallback {
            override fun onUserEarnedReward(reward: RewardItem) {
                earned = reward
            }
        })

        ad.simulateReward(RewardItem(5, "coins"))
        assertEquals(RewardItem(5, "coins"), earned)
    }

    @Test
    fun `controller state is directly settable by tests`() {
        val ad = FakeInterstitialAd()

        ad.state.value = AdState.Loaded(loadedAtMs = 123L)
        ad.isReady = true

        assertTrue(ad.isReady)
        assertEquals(AdState.Loaded(123L), ad.state.value)
    }

    @Test
    fun `full screen ads track load calls`() {
        val interstitial = FakeInterstitialAd()
        val rewarded = FakeRewardedAd()
        val appOpen = FakeAppOpenAd()
        val banner = FakeBannerAdController()
        val native = FakeNativeAdController()

        interstitial.load()
        rewarded.load()
        appOpen.load()
        banner.load()
        native.load()

        assertEquals(1, interstitial.loadCallCount)
        assertEquals(1, rewarded.loadCallCount)
        assertEquals(1, appOpen.loadCallCount)
        assertEquals(1, banner.loadCallCount)
        assertEquals(1, native.loadCallCount)
    }

    @Test
    fun `banner and native controllers default to idle`() {
        assertFalse(FakeBannerAdController().state.value is AdState.Loaded)
        assertEquals(AdState.Idle, FakeNativeAdController().state.value)
    }
}
