package com.wz.base.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Holds onboarding page state and completes/skips the flow, persisting the flag and routing to Auth.
 */
@HiltViewModel
class OnboardingViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val navigator: Navigator,
    ) : ViewModel() {
        private val _currentPage = MutableStateFlow(0)
        val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

        fun onPageSelected(page: Int) {
            _currentPage.value = page
        }

        fun getStarted() {
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
                navigator.navigate(NavTarget.Auth)
            }
        }

        fun skip() {
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
                navigator.navigate(NavTarget.Auth)
            }
        }
    }
