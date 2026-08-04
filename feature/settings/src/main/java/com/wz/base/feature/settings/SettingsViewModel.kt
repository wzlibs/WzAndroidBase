package com.wz.base.feature.settings

import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.AuthPreferences
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Settings: theme mode, locale, app version, rate/terms/privacy placeholders, logout.
 * Theme/locale are persisted to DataStore; the Activity applies them immediately.
 */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val authPreferences: AuthPreferences,
        private val navigator: Navigator,
    ) : androidx.lifecycle.ViewModel() {
        private val _themeMode = MutableStateFlow(SettingsRepository.THEME_SYSTEM)
        val themeMode: StateFlow<String> = _themeMode.asStateFlow()

        private val _localeTag = MutableStateFlow(SettingsRepository.LOCALE_SYSTEM)
        val localeTag: StateFlow<String> = _localeTag.asStateFlow()

        private val _appVersion = MutableStateFlow("")
        val appVersion: StateFlow<String> = _appVersion.asStateFlow()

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

        fun logout() {
            viewModelScope.launch {
                authPreferences.clearSession()
                navigator.navigate(NavTarget.Auth)
            }
        }
    }
