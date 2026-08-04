package com.wavez.wzandroidbase.feature.settings

import androidx.lifecycle.viewModelScope
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import com.wavez.base.update.NoOpUpdateChecker
import com.wavez.base.update.UpdateChecker
import com.wavez.base.update.UpdateInfo
import com.wavez.wzandroidbase.AppLinks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Optional
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data object RateAppEvent : UiEvent
data object ShareAppEvent : UiEvent
data object FeedbackAppEvent : UiEvent
data class UpdateAvailableEvent(val updateInfo: UpdateInfo, val playStoreUrl: String) : UiEvent
data object NoUpdateEvent : UiEvent

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val updateCheckerOptional: Optional<UpdateChecker>,
    private val appLinks: AppLinks,
) : BaseViewModel() {

    val themeMode = settingsRepository.themeMode
    val localeTag = settingsRepository.localeTag

    private val updateChecker: UpdateChecker
        get() = updateCheckerOptional.orElse(NoOpUpdateChecker())

    fun selectThemeMode(mode: ThemeMode) {
        persist { settingsRepository.setThemeMode(mode) }
    }

    fun selectLocale(tag: String?) {
        persist { settingsRepository.setLocale(tag) }
    }

    fun openRate() = sendEvent(RateAppEvent)

    fun openShare() = sendEvent(ShareAppEvent)

    fun openFeedback() = sendEvent(FeedbackAppEvent)

    fun checkForUpdates() {
        viewModelScope.launch {
            val info = updateChecker.checkCurrentVersion()
            if (info != null) {
                sendEvent(UpdateAvailableEvent(info, appLinks.playStoreUrl))
            } else {
                sendEvent(NoUpdateEvent)
            }
        }
    }

    // Never drop a settings write if the user exits the screen mid-coroutine (e.g. immediately
    // after tapping a locale/theme option).
    private fun persist(block: suspend () -> Unit) {
        viewModelScope.launch {
            withContext(NonCancellable) { block() }
        }
    }
}
