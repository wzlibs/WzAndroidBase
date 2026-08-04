package com.wavez.base.ads

import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.nativead.NativeAdController
import com.adflow.core.rewarded.RewardedAd
import javax.inject.Inject

/**
 * Seam cho toàn bộ ad format của adflow. Consumer chỉ phụ thuộc interface này, không bao giờ
 * gọi [AdFlow] trực tiếp — cho phép `FakeAdGateway` trong unit test (`:core:testing`).
 */
interface AdGateway {
    fun interstitial(placementId: String): InterstitialAd
    fun rewarded(placementId: String): RewardedAd
    fun appOpen(placementId: String): AppOpenAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
}

/** Pass-through 1 dòng tới [AdFlow] static thật (source of truth adflow). */
class AdFlowGateway @Inject constructor() : AdGateway {
    override fun interstitial(placementId: String) = AdFlow.interstitial(placementId)
    override fun rewarded(placementId: String) = AdFlow.rewarded(placementId)
    override fun appOpen(placementId: String) = AdFlow.appOpen(placementId)
    override fun banner(placementId: String) = AdFlow.banner(placementId)
    override fun native(placementId: String) = AdFlow.native(placementId)
}
