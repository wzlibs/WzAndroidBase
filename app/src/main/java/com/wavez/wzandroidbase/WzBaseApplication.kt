package com.wavez.wzandroidbase

import android.app.Application
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.common.PremiumGate
import com.wavez.base.common.AllowAllPremiumGate
import com.wavez.base.common.di.ApplicationScope
import com.wavez.base.network.NetworkMonitor
import dagger.hilt.android.HiltAndroidApp
import java.util.Optional
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject lateinit var networkMonitor: NetworkMonitor
    @Inject lateinit var premiumGateOptional: Optional<PremiumGate>
    @Inject lateinit var entitlementRepository: EntitlementRepository
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    // :core:ads intentionally leaves PremiumGate unbound by default (see AdsModule) so a
    // future :billing module can provide its own without a Dagger duplicate-binding conflict.
    private val premiumGate: PremiumGate
        get() = premiumGateOptional.orElseGet(::AllowAllPremiumGate)

    override fun onCreate() {
        super.onCreate()
        networkMonitor.start()
        applicationScope.launch { entitlementRepository.connect() }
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
