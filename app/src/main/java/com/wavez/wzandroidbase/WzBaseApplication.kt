package com.wavez.wzandroidbase

import android.app.Application
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
import com.wavez.base.common.AdServingPolicy
import com.wavez.base.common.AllowAllAdServingPolicy
import com.wavez.base.network.NetworkMonitor
import dagger.hilt.android.HiltAndroidApp
import java.util.Optional
import javax.inject.Inject

@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject lateinit var networkMonitor: NetworkMonitor
    @Inject lateinit var adServingPolicyOptional: Optional<AdServingPolicy>

    // :core:ads intentionally leaves AdServingPolicy unbound by default (see AdsModule) so a
    // future :billing module can provide its own without a Dagger duplicate-binding conflict.
    private val adServingPolicy: AdServingPolicy
        get() = adServingPolicyOptional.orElseGet(::AllowAllAdServingPolicy)

    override fun onCreate() {
        super.onCreate()
        networkMonitor.start()
        AdFlow.initialize(this) {
            network = AdMobNetwork()
            interstitial(NAVIGATION_INTERSTITIAL_PLACEMENT) {
                adUnits("ca-app-pub-3940256099942544/1033173712")
                loadWhen { adServingPolicy.canLoad(NAVIGATION_INTERSTITIAL_PLACEMENT) }
                showWhen { adServingPolicy.canShow(NAVIGATION_INTERSTITIAL_PLACEMENT) }
            }
        }
    }

    private companion object {
        const val NAVIGATION_INTERSTITIAL_PLACEMENT = "showcase_navigation_interstitial"
    }
}
