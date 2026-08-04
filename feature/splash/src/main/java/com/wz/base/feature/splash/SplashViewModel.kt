package com.wz.base.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Decides the first screen after splash: not-onboarded → Onboarding; else → Home.
 */
@HiltViewModel
class SplashViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        private val _startTarget = MutableStateFlow<NavTarget?>(null)
        val startTarget: StateFlow<NavTarget?> = _startTarget.asStateFlow()

        init {
            decideStartTarget()
        }

        private fun decideStartTarget() {
            viewModelScope.launch {
                _startTarget.value = resolveStartTarget(settingsRepository.onboardingDone.first())
            }
        }
    }

/**
 * Pure routing decision — extracted for unit testing.
 */
internal fun resolveStartTarget(onboardingDone: Boolean): NavTarget = if (!onboardingDone) NavTarget.Onboarding else NavTarget.Home
