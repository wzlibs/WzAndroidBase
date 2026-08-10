package com.wz.base.app

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.adflow.admob.AdMobNetwork
import com.adflow.admob.nativead.DefaultMediumNativeAdRenderer
import com.adflow.core.AdFlow
import com.adflow.core.banner.BannerSize
import com.adflow.core.config.AdRule
import com.adflow.core.consent.ConsentDebugGeography
import com.src.billing_library.model.product.BillingProduct
import com.wz.base.BuildConfig
import com.wz.base.core.ads.AdGateway
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.ads.AppOpenForegroundController
import com.wz.base.core.billing.BillingRepository
import com.wz.base.core.common.Logger
import com.wz.base.core.data.local.datastore.SettingsRepository
import com.wz.base.core.remoteconfig.RemoteConfig
import com.wz.base.core.remoteconfig.RemoteConfigApplierDispatcher
import com.wz.base.core.remoteconfig.RemoteConfigStore
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

internal fun bannerAdRule(adServeGate: AdServeGate): AdRule = AdRule { adServeGate.isAdsEnabled() }

internal fun nativeAdRule(adServeGate: AdServeGate): AdRule = AdRule { adServeGate.isAdsEnabled() }

/**
 * Application entry. Sets up Hilt, applies persisted theme, initializes adflow (all placements
 * with test ad unit IDs), applies cached remote config, refreshes remote config and re-applies it,
 * and connects billing on startup. Ads are not loaded here — they are requested only after GDPR
 * consent is resolved in the splash flow.
 */
@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var billingRepository: BillingRepository

    @Inject
    lateinit var billingProducts: List<BillingProduct>

    @Inject
    lateinit var remoteConfig: RemoteConfig

    @Inject
    lateinit var remoteConfigStore: RemoteConfigStore

    @Inject
    lateinit var applierDispatcher: RemoteConfigApplierDispatcher

    @Inject
    lateinit var adGateway: AdGateway

    @Inject
    lateinit var adServeGate: AdServeGate

    @Inject
    lateinit var logger: Logger

    private val testDeviceHashedIds: List<String> =
        listOf(
            "BE15C6ACBE319CB8A882B686E6DE1832",
        )

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applySavedTheme()
        initializeAdFlow()
        AppOpenForegroundController(adGateway).register(this)

        // Apply cached Remote Config values (SharedPreferences) immediately on startup.
        logger.i(TAG, "onCreate: applying cached remote config")
        applierDispatcher.applyAll(remoteConfigStore)

        applicationScope.launch {
            settingsRepository.recordLaunch()
            remoteConfig.refresh()
            // Re-apply once fresh Remote Config values have been fetched and cached.
            logger.i(TAG, "refresh done: re-applying remote config")
            applierDispatcher.applyAll(remoteConfigStore)
            billingRepository.connect(billingProducts)
        }
    }

    private fun initializeAdFlow() {
        AdFlow.initialize(this) {
            network = AdMobNetwork()

            if (BuildConfig.DEBUG) {
                consentDebug {
                    geography = ConsentDebugGeography.EEA
                    testDeviceHashedIds = this@WzBaseApplication.testDeviceHashedIds
                }
            }

            interstitial(AdPlacements.SPLASH_INTERSTITIAL) {
                adUnits(AdMobTestIds.INTERSTITIAL)
                preload = false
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
                val rule = bannerAdRule(adServeGate)
                loadWhen(rule)
                showWhen(rule)
            }
            native(AdPlacements.NATIVE) {
                adUnits(AdMobTestIds.NATIVE)
                renderer = DefaultMediumNativeAdRenderer()
                val rule = nativeAdRule(adServeGate)
                loadWhen(rule)
                showWhen(rule)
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

    private companion object {
        const val TAG = "WzBaseApplication"
    }
}
