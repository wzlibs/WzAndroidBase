package com.wavez.wzandroidbase

import android.app.Application
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.common.AllowAllPremiumGate
import com.wavez.base.common.PremiumGate
import com.wavez.base.common.di.ApplicationScope
import com.wavez.base.network.NetworkMonitor
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import java.util.Optional
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject lateinit var networkMonitor: NetworkMonitor
    @Inject lateinit var premiumGateOptional: Optional<PremiumGate>
    @Inject lateinit var entitlementRepository: EntitlementRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject @ApplicationScope lateinit var applicationScope: CoroutineScope

    // :core:ads intentionally leaves PremiumGate unbound by default (see AdsModule) so
    // :core:billing can provide its own without a Dagger duplicate-binding conflict.
    private val premiumGate: PremiumGate
        get() = premiumGateOptional.orElseGet(::AllowAllPremiumGate)

    override fun onCreate() {
        super.onCreate()
        // Prime persisted settings before the first activity attaches, so LocaleProvider (resolved
        // synchronously in attachBaseContext) and the onboarding flag read the real values rather
        // than the pre-load defaults. One-time read of a tiny preferences file.
        runBlocking { settingsRepository.awaitLoaded() }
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
