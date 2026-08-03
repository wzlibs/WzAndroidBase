package com.wavez.base.ads

import com.adflow.core.banner.BannerAdController
import com.adflow.core.fullscreen.AppOpenAd
import com.adflow.core.fullscreen.InterstitialAd
import com.adflow.core.nativead.NativeAdController
import com.adflow.core.rewarded.RewardedAd

interface AdGateway {
    fun interstitial(placementId: String): InterstitialAd
    fun rewarded(placementId: String): RewardedAd
    fun appOpen(placementId: String): AppOpenAd
    fun banner(placementId: String): BannerAdController
    fun native(placementId: String): NativeAdController
}
