package com.wavez.wzandroidbase.feature.onboarding

import androidx.lifecycle.viewModelScope
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data object OnboardingDoneEvent : UiEvent

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : BaseViewModel() {

    /** Marks onboarding as completed and dismisses the screen. */
    fun finish() {
        viewModelScope.launch {
            withContext(NonCancellable) { settingsRepository.setOnboardingSeen() }
        }
        sendEvent(OnboardingDoneEvent)
    }

    /** Dismisses the screen without marking onboarding as seen (it can be re-opened later). */
    fun skip() = sendEvent(OnboardingDoneEvent)
}
