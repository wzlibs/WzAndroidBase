package com.wavez.base.testing

import android.app.Activity
import com.adflow.core.AdListener
import com.adflow.core.AdState
import com.adflow.core.AdFlowError
import com.adflow.core.BlockReason
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.FullScreenAd
import com.adflow.core.fullscreen.FullScreenCallback
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.nativead.NativeAdController
import com.adflow.core.rewarded.RewardItem
import com.adflow.core.rewarded.RewardedAd
import com.adflow.core.rewarded.RewardedAdCallback
import com.wavez.base.ads.AdGateway
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Controllable [AdGateway] test double. Tests drive the controller each method returns (or swap
 * it outright) and assert the `placementId`s requested, without touching the real adflow SDK.
 */
class FakeAdGateway : AdGateway {

    val interstitialRequests = mutableListOf<String>()
    val rewardedRequests = mutableListOf<String>()
    val appOpenRequests = mutableListOf<String>()
    val bannerRequests = mutableListOf<String>()
    val nativeRequests = mutableListOf<String>()

    var interstitialResult: FakeInterstitialAd = FakeInterstitialAd()
    var rewardedResult: FakeRewardedAd = FakeRewardedAd()
    var appOpenResult: FakeAppOpenAd = FakeAppOpenAd()
    var bannerResult: FakeBannerAdController = FakeBannerAdController()
    var nativeResult: FakeNativeAdController = FakeNativeAdController()

    override fun interstitial(placementId: String): FakeInterstitialAd =
        interstitialResult.also { interstitialRequests += placementId }

    override fun rewarded(placementId: String): FakeRewardedAd =
        rewardedResult.also { rewardedRequests += placementId }

    override fun appOpen(placementId: String): FakeAppOpenAd =
        appOpenResult.also { appOpenRequests += placementId }

    override fun banner(placementId: String): FakeBannerAdController =
        bannerResult.also { bannerRequests += placementId }

    override fun native(placementId: String): FakeNativeAdController =
        nativeResult.also { nativeRequests += placementId }
}

/** Shared implementation for the full-screen ad types ([FakeInterstitialAd]/[FakeAppOpenAd]/[FakeRewardedAd]). */
abstract class FakeFullScreenAd : FullScreenAd {
    override var placementId: String = "fake_placement"
    override val state: MutableStateFlow<AdState> = MutableStateFlow(AdState.Idle)
    override var isReady: Boolean = false
    override var canShow: Boolean = false

    var loadCallCount: Int = 0
        private set

    override fun load() {
        loadCallCount += 1
    }

    override fun addListener(listener: AdListener) = Unit
    override fun removeListener(listener: AdListener) = Unit
}

class FakeInterstitialAd : FakeFullScreenAd(), InterstitialAd {
    var lastShownCallback: FullScreenCallback? = null
    var lastShownActivity: Activity? = null

    override fun show(activity: Activity, callback: FullScreenCallback) {
        lastShownActivity = activity
        lastShownCallback = callback
    }

    fun simulateDismissed() {
        lastShownCallback?.onAdDismissed()
    }

    fun simulateFailedToShow(error: AdFlowError = AdFlowError(AdFlowError.Codes.SHOW_FAILED, "fake")) {
        lastShownCallback?.onAdFailedToShow(error)
    }

    fun simulateBlocked(reason: BlockReason = BlockReason.STILL_LOADING) {
        lastShownCallback?.onAdBlocked(reason)
    }
}

class FakeAppOpenAd : FakeFullScreenAd(), AppOpenAd {
    var lastShownCallback: FullScreenCallback? = null
    var lastShownActivity: Activity? = null

    override fun show(activity: Activity, callback: FullScreenCallback) {
        lastShownActivity = activity
        lastShownCallback = callback
    }
}

class FakeRewardedAd : FakeFullScreenAd(), RewardedAd {
    var lastShownCallback: RewardedAdCallback? = null
    var lastShownActivity: Activity? = null

    override fun show(activity: Activity, callback: RewardedAdCallback) {
        lastShownActivity = activity
        lastShownCallback = callback
    }

    fun simulateReward(reward: RewardItem = RewardItem(1, "coins")) {
        lastShownCallback?.onUserEarnedReward(reward)
    }
}

class FakeBannerAdController : BannerAdController {
    override var placementId: String = "fake_banner"
    override val state: MutableStateFlow<AdState> = MutableStateFlow(AdState.Idle)

    var loadCallCount: Int = 0
        private set

    override fun load() {
        loadCallCount += 1
    }

    override fun addListener(listener: AdListener) = Unit
    override fun removeListener(listener: AdListener) = Unit
}

class FakeNativeAdController : NativeAdController {
    override var placementId: String = "fake_native"
    override val state: MutableStateFlow<AdState> = MutableStateFlow(AdState.Idle)

    var loadCallCount: Int = 0
        private set

    var reloadCallCount: Int = 0
        private set

    override fun load() {
        loadCallCount += 1
    }

    override fun reload() {
        reloadCallCount += 1
    }

    override fun addListener(listener: AdListener) = Unit
    override fun removeListener(listener: AdListener) = Unit
}
