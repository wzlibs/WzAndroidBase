package com.wz.base.feature.settings

import androidx.lifecycle.viewModelScope
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.data.local.datastore.SettingsRepository
import com.wz.base.core.update.UpdateChecker
import com.wz.base.core.update.UpdateStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Optional
import javax.inject.Inject

/**
 * Settings: theme mode, locale, app version, rate/terms/privacy placeholders, update check.
 * Theme/locale are persisted to DataStore; the Activity applies them immediately. User actions are
 * logged via [AnalyticsTracker] with stable event/param names.
 */
@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val updateChecker: Optional<UpdateChecker>,
        private val analyticsTracker: AnalyticsTracker,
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
            analyticsTracker.logEvent(
                AnalyticsEventNames.SETTINGS_CHANGE,
                mapOf(
                    AnalyticsParam.ITEM_ID to "theme",
                    AnalyticsParam.THEME_MODE to mode,
                    AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName,
                ),
            )
            viewModelScope.launch {
                settingsRepository.setThemeMode(mode)
            }
        }

        fun setLocaleTag(tag: String) {
            _localeTag.value = tag
            analyticsTracker.logEvent(
                AnalyticsEventNames.SETTINGS_CHANGE,
                mapOf(
                    AnalyticsParam.ITEM_ID to "language",
                    AnalyticsParam.LOCALE_TAG to tag,
                    AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName,
                ),
            )
            viewModelScope.launch {
                settingsRepository.setLocaleTag(tag)
            }
        }

        fun checkForUpdates() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.UPDATE_CHECK,
                mapOf(AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName),
            )
            viewModelScope.launch {
                _updateStatus.value = updateChecker.orElse(null)?.check()
            }
        }

        private val _ratePromptAllowed = MutableStateFlow(false)
        val ratePromptAllowed: StateFlow<Boolean> = _ratePromptAllowed.asStateFlow()

        fun requestRatePrompt() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.RATE_PROMPT,
                mapOf(AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName),
            )
            viewModelScope.launch {
                _ratePromptAllowed.value = settingsRepository.shouldShowRatePrompt()
            }
        }

        fun onRowClicked(rowId: String) {
            analyticsTracker.logEvent(
                AnalyticsEventNames.SETTINGS_ROW_CLICK,
                mapOf(
                    AnalyticsParam.ITEM_ID to rowId,
                    AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName,
                ),
            )
        }

        fun logExternalLinkOpen(rowId: String) {
            analyticsTracker.logEvent(
                AnalyticsEventNames.EXTERNAL_LINK_OPEN,
                mapOf(
                    AnalyticsParam.ITEM_ID to rowId,
                    AnalyticsParam.SCREEN_NAME to SettingsActivity.analyticsScreenName,
                ),
            )
        }
    }
