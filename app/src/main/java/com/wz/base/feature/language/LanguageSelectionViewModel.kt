package com.wz.base.feature.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.data.local.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Persists the chosen locale on first launch. The Activity navigates to Onboarding directly right
 * after calling this.
 */
@HiltViewModel
class LanguageSelectionViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val analyticsTracker: AnalyticsTracker,
    ) : ViewModel() {
        fun next(selectedCode: String) {
            analyticsTracker.logEvent(
                AnalyticsEventNames.LANGUAGE_SELECTED,
                mapOf(AnalyticsParam.LANGUAGE_CODE to selectedCode),
            )
            viewModelScope.launch {
                settingsRepository.setLocaleTag(selectedCode)
            }
        }
    }
