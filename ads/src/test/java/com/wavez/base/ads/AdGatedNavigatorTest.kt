package com.wavez.base.ads

import android.app.Activity
import com.adflow.core.AdListener
import com.adflow.core.AdState
import com.adflow.core.BlockReason
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.FullScreenCallback
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.nativead.NativeAdController
import com.adflow.core.rewarded.RewardedAd
import com.wavez.base.common.NavTarget
import com.wavez.base.common.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

class AdGatedNavigatorTest {
    @Test
    fun `continues navigation once when an ad is blocked then dismissed`() {
        val delegate = RecordingNavigator()
        val interstitial = FakeInterstitialAd()
        val navigator = AdGatedNavigator(
            delegate = delegate,
            activity = Activity(),
            adGateway = FakeAdGateway(interstitial),
            placementId = "navigation",
        )

        navigator.navigate(TestTarget)
        interstitial.callback?.onAdBlocked(BlockReason.STILL_LOADING)
        interstitial.callback?.onAdDismissed()

        assertEquals(listOf(TestTarget), delegate.targets)
    }

    private data object TestTarget : NavTarget

    private class RecordingNavigator : Navigator {
        val targets = mutableListOf<NavTarget>()
        override fun navigate(target: NavTarget) {
            targets += target
        }

        override fun back() = Unit
    }

    private class FakeAdGateway(private val interstitial: InterstitialAd) : AdGateway {
        override fun interstitial(placementId: String) = interstitial
        override fun rewarded(placementId: String): RewardedAd = error("Unused")
        override fun appOpen(placementId: String): AppOpenAd = error("Unused")
        override fun banner(placementId: String): BannerAdController = error("Unused")
        override fun native(placementId: String): NativeAdController = error("Unused")
    }

    private class FakeInterstitialAd : InterstitialAd {
        override val placementId = "navigation"
        override val state: StateFlow<AdState> = MutableStateFlow(AdState.Idle)
        override val isReady = false
        override val canShow = false
        var callback: FullScreenCallback? = null

        override fun load() = Unit
        override fun addListener(listener: AdListener) = Unit
        override fun removeListener(listener: AdListener) = Unit
        override fun show(activity: Activity, callback: FullScreenCallback) {
            this.callback = callback
        }
    }
}
