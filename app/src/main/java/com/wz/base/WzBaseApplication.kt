package com.wz.base

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.adflow.admob.AdMobNetwork
import com.adflow.core.AdFlow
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
 * Application entry. Sets up Hilt, applies persisted theme, initializes adflow, refreshes
 * remote config, and connects billing on startup.
 */
@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var remoteConfig: Optional<RemoteConfig>

    @Inject
    lateinit var entitlementRepository: EntitlementRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        applySavedTheme()
        initializeAdFlow()
        applicationScope.launch {
            settingsRepository.recordLaunch()
            remoteConfig.orElse(null)?.refresh()
            entitlementRepository.connect(emptyList())
        }
    }

    private fun initializeAdFlow() {
        AdFlow.initialize(this) {
            network = AdMobNetwork()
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
}
