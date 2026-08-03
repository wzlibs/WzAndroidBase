package com.wavez.wzandroidbase

import android.app.Application
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
import com.wavez.base.common.PremiumGate
import com.wavez.base.network.NetworkMonitor
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject lateinit var networkMonitor: NetworkMonitor
    @Inject lateinit var premiumGate: PremiumGate

    override fun onCreate() {
        super.onCreate()
        networkMonitor.start()
        AdFlow.initialize(this) {
            network = AdMobNetwork()
            interstitial(NAVIGATION_INTERSTITIAL_PLACEMENT) {
                adUnits("ca-app-pub-3940256099942544/1033173712")
                loadWhen { !premiumGate.isPremiumBlocking() }
                showWhen { !premiumGate.isPremiumBlocking() }
            }
        }
    }

    private companion object {
        const val NAVIGATION_INTERSTITIAL_PLACEMENT = "showcase_navigation_interstitial"
    }
}
