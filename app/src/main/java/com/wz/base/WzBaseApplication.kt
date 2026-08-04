package com.wz.base

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Application entry. Sets up Hilt and applies persisted theme on launch.
 */
@HiltAndroidApp
class WzBaseApplication : Application() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applySavedTheme()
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
