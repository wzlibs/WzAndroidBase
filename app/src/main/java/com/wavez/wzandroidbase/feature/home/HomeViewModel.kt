package com.wavez.wzandroidbase.feature.home

import androidx.lifecycle.viewModelScope
import com.wavez.base.common.BaseViewModel
import com.wavez.base.common.UiEvent
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.navigation.AppTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

data class NavigateHomeEvent(val target: AppTarget) : UiEvent

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : BaseViewModel() {

    init {
        // First launch: route to onboarding before the home screen settles. Reads the persisted
        // flag directly (awaiting the DataStore value), not the pre-load default.
        viewModelScope.launch {
            if (!settingsRepository.isOnboardingSeen()) {
                sendEvent(NavigateHomeEvent(AppTarget.Onboarding))
            }
        }
    }

    fun openSettings() = sendEvent(NavigateHomeEvent(AppTarget.Settings))

    fun openOnboarding() = sendEvent(NavigateHomeEvent(AppTarget.Onboarding))

    fun openPaywall() = sendEvent(NavigateHomeEvent(AppTarget.Paywall))

    fun openViewShowcase() = sendEvent(NavigateHomeEvent(AppTarget.ViewShowcase))

    fun openComposeShowcase() = sendEvent(NavigateHomeEvent(AppTarget.ComposeShowcase))
}
