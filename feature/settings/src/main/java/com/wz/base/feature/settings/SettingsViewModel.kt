package com.wz.base.feature.settings

import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.AuthPreferences
import com.wz.base.datastore.SettingsRepository
import com.wz.base.update.UpdateChecker
import com.wz.base.update.UpdateStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Optional
import javax.inject.Inject

/**
 * Settings: theme mode, locale, app version, rate/terms/privacy placeholders, update check, logout.
 * Theme/locale are persisted to DataStore; the Activity applies them immediately.
 */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val authPreferences: AuthPreferences,
        private val navigator: Navigator,
        private val updateChecker: Optional<UpdateChecker>,
    ) : androidx.lifecycle.ViewModel() {
        private val _themeMode = MutableStateFlow(SettingsRepository.THEME_SYSTEM)
        val themeMode: StateFlow<String> = _themeMode.asStateFlow()

        private val _localeTag = MutableStateFlow(SettingsRepository.LOCALE_SYSTEM)
        val localeTag: StateFlow<String> = _localeTag.asStateFlow()

        private val _appVersion = MutableStateFlow("")
        val appVersion: StateFlow<String> = _appVersion.asStateFlow()

        private val _updateStatus = MutableStateFlow<UpdateStatus?>(null)
        val updateStatus: StateFlow<UpdateStatus?> = _updateStatus.asStateFlow()

        init {
            viewModelScope.launch {
                _themeMode.value = settingsRepository.themeMode.first()
                _localeTag.value = settingsRepository.localeTag.first()
            }
        }

        fun setAppVersion(version: String) {
            _appVersion.value = version
        }

        fun setThemeMode(mode: String) {
            _themeMode.value = mode
            viewModelScope.launch {
                settingsRepository.setThemeMode(mode)
            }
        }

        fun setLocaleTag(tag: String) {
            _localeTag.value = tag
            viewModelScope.launch {
                settingsRepository.setLocaleTag(tag)
            }
        }

        fun checkForUpdates() {
            viewModelScope.launch {
                _updateStatus.value = updateChecker.orElse(null)?.check()
            }
        }

        private val _ratePromptAllowed = MutableStateFlow(false)
        val ratePromptAllowed: StateFlow<Boolean> = _ratePromptAllowed.asStateFlow()

        fun requestRatePrompt() {
            viewModelScope.launch {
                _ratePromptAllowed.value = settingsRepository.shouldShowRatePrompt()
            }
        }

        fun logout() {
            viewModelScope.launch {
                authPreferences.clearSession()
                navigator.navigate(NavTarget.Auth)
            }
        }
    }
