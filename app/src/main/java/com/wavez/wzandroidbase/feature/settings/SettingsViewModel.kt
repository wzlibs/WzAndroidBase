package com.wavez.wzandroidbase.feature.settings

import androidx.lifecycle.viewModelScope
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

data object RateAppEvent : UiEvent
data object ShareAppEvent : UiEvent
data object FeedbackAppEvent : UiEvent

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : BaseViewModel() {

    val themeMode = settingsRepository.themeMode
    val localeTag = settingsRepository.localeTag

    fun selectThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun selectLocale(tag: String?) {
        viewModelScope.launch { settingsRepository.setLocale(tag) }
    }

    fun openRate() = sendEvent(RateAppEvent)

    fun openShare() = sendEvent(ShareAppEvent)

    fun openFeedback() = sendEvent(FeedbackAppEvent)
}
