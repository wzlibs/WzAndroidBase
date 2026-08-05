package com.wz.base.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Persists the chosen locale on first launch and routes to Onboarding.
 */
@HiltViewModel
class LanguageSelectionViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val navigator: Navigator,
    ) : ViewModel() {
        fun next(selectedCode: String) {
            viewModelScope.launch {
                settingsRepository.setLocaleTag(selectedCode)
                navigator.navigate(NavTarget.Onboarding)
            }
        }
    }
