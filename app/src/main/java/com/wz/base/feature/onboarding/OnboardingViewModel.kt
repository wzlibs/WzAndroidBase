package com.wz.base.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.data.local.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Holds onboarding page state and persists the onboarding-done flag on complete/skip. The
 * Activity navigates to Home directly right after calling these.
 */
@HiltViewModel
class OnboardingViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        private val _currentPage = MutableStateFlow(0)
        val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

        fun onPageSelected(page: Int) {
            _currentPage.value = page
        }

        fun getStarted() {
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
            }
        }

        fun skip() {
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
            }
        }
    }
