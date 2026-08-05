package com.wz.base.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.datastore.SettingsRepository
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
    ) : ViewModel() {
        fun next(selectedCode: String) {
            viewModelScope.launch {
                settingsRepository.setLocaleTag(selectedCode)
            }
        }
    }
