package com.wavez.base.ads

import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.nativead.NativeAdController
import com.adflow.core.rewarded.RewardedAd
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdFlowGateway @Inject constructor() : AdGateway {
    override fun interstitial(placementId: String): InterstitialAd = AdFlow.interstitial(placementId)
    override fun rewarded(placementId: String): RewardedAd = AdFlow.rewarded(placementId)
    override fun appOpen(placementId: String): AppOpenAd = AdFlow.appOpen(placementId)
    override fun banner(placementId: String): BannerAdController = AdFlow.banner(placementId)
    override fun native(placementId: String): NativeAdController = AdFlow.native(placementId)
}
