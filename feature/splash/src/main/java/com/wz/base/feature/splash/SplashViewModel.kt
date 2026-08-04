package com.wz.base.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.common.NavTarget
import com.wz.base.datastore.AuthPreferences
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Decides the first screen after splash following §5.1:
 * not-onboarded → Onboarding; else not-authenticated → Auth; else → Home.
 */
@HiltViewModel
class SplashViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val authPreferences: AuthPreferences,
    ) : ViewModel() {
        private val _startTarget = MutableStateFlow<NavTarget?>(null)
        val startTarget: StateFlow<NavTarget?> = _startTarget.asStateFlow()

        init {
            decideStartTarget()
        }

        private fun decideStartTarget() {
            viewModelScope.launch {
                _startTarget.value =
                    resolveStartTarget(
                        onboardingDone = settingsRepository.onboardingDone.first(),
                        authenticated = authPreferences.isAuthenticated.first(),
                    )
            }
        }
    }

/**
 * Pure routing decision per §5.1 — extracted for unit testing.
 */
internal fun resolveStartTarget(
    onboardingDone: Boolean,
    authenticated: Boolean,
): NavTarget =
    if (!onboardingDone) {
        NavTarget.Onboarding
    } else if (!authenticated) {
        NavTarget.Auth
    } else {
        NavTarget.Home
    }
