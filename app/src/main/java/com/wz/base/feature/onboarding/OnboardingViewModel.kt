package com.wz.base.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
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
        private val analyticsTracker: AnalyticsTracker,
    ) : ViewModel() {
        private val _currentPage = MutableStateFlow(0)
        val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

        fun onPageSelected(page: Int) {
            _currentPage.value = page
            analyticsTracker.logEvent(
                AnalyticsEventNames.ONBOARDING_PAGE_VIEW,
                mapOf(
                    AnalyticsParam.PAGE_INDEX to page,
                    AnalyticsParam.SCREEN_NAME to OnboardingActivity.analyticsScreenName,
                ),
            )
        }

        fun onNextClicked() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.ONBOARDING_NEXT,
                mapOf(AnalyticsParam.SCREEN_NAME to OnboardingActivity.analyticsScreenName),
            )
        }

        fun getStarted() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.ONBOARDING_COMPLETE,
                mapOf(AnalyticsParam.SCREEN_NAME to OnboardingActivity.analyticsScreenName),
            )
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
            }
        }

        fun skip() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.ONBOARDING_SKIP,
                mapOf(AnalyticsParam.SCREEN_NAME to OnboardingActivity.analyticsScreenName),
            )
            viewModelScope.launch {
                settingsRepository.setOnboardingDone(true)
            }
        }
    }
