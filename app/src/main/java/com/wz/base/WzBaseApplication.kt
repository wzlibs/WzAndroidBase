package com.wz.base

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerSize
import com.wz.base.ads.AdGateway
import com.wz.base.ads.AdPlacements
import com.wz.base.billing.EntitlementRepository
import com.wz.base.datastore.SettingsRepository
import com.wz.base.remoteconfig.RemoteConfig
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Optional
import javax.inject.Inject

/**
 * Application entry. Sets up Hilt, applies persisted theme, initializes adflow (all placements
 * with test ad unit IDs), refreshes remote config, and connects billing on startup.
 */
@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var remoteConfig: Optional<RemoteConfig>

    @Inject
    lateinit var entitlementRepository: EntitlementRepository

    @Inject
    lateinit var adGateway: AdGateway

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applySavedTheme()
        initializeAdFlow()
        adGateway.loadInterstitial(AdPlacements.NAVIGATION_INTERSTITIAL)
        applicationScope.launch {
            settingsRepository.recordLaunch()
            remoteConfig.orElse(null)?.refresh()
            entitlementRepository.connect(emptyList())
        }
    }

    private fun initializeAdFlow() {
        AdFlow.initialize(this) {
            network = AdMobNetwork()

            interstitial(AdPlacements.SPLASH_INTERSTITIAL) {
                adUnits(AdMobTestIds.INTERSTITIAL)
            }
            interstitial(AdPlacements.NAVIGATION_INTERSTITIAL) {
                adUnits(AdMobTestIds.INTERSTITIAL)
            }
            appOpen(AdPlacements.APP_OPEN) {
                adUnits(AdMobTestIds.APP_OPEN)
            }
            rewarded(AdPlacements.REWARDED) {
                adUnits(AdMobTestIds.REWARDED)
            }
            banner(AdPlacements.BANNER) {
                adUnits(AdMobTestIds.BANNER)
                size = BannerSize.ADAPTIVE
            }
            native(AdPlacements.NATIVE) {
                adUnits(AdMobTestIds.NATIVE)
            }
        }
    }

    private fun applySavedTheme() {
        applicationScope.launch {
            val mode = settingsRepository.themeMode.first()
            val nightMode =
                when (mode) {
                    SettingsRepository.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                    SettingsRepository.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                    else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                }
            AppCompatDelegate.setDefaultNightMode(nightMode)
        }
    }

    private object AdMobTestIds {
        const val INTERSTITIAL = "ca-app-pub-3940256099942544/1033173712"
        const val APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
        const val REWARDED = "ca-app-pub-3940256099942544/5224354917"
        const val BANNER = "ca-app-pub-3940256099942544/6300978111"
        const val NATIVE = "ca-app-pub-3940256099942544/2247696110"
    }
}
