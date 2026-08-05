package com.wz.base.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.ads.AdGateway
import com.wz.base.ads.AdPlacements
import com.wz.base.ads.AdState
import com.wz.base.common.NavTarget
import com.wz.base.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/**
 * Splash routing + interstitial ad timing per spec §5.5:
 * - loads the splash interstitial on start,
 * - waits a MINIMUM of [MIN_WAIT_MS] (5s),
 * - from 5s to 8s shows the ad as soon as it is [AdState.Loaded],
 * - at 8s navigates without showing if no ad was ready,
 * - if the ad is showing when 8s is reached, navigation waits for [onAdClosed].
 */
@HiltViewModel
class SplashViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val adGateway: AdGateway,
    ) : ViewModel() {
        private val _startTarget = MutableStateFlow<NavTarget?>(null)
        val startTarget: StateFlow<NavTarget?> = _startTarget.asStateFlow()

        private val _showAdRequested = MutableStateFlow(false)
        val showAdRequested: StateFlow<Boolean> = _showAdRequested.asStateFlow()

        private var pendingTarget: NavTarget? = null
        private var adShown = false

        init {
            runSplash()
        }

        private fun runSplash() {
            viewModelScope.launch {
                pendingTarget = resolveStartTarget(settingsRepository.onboardingDone.first())
                adGateway.loadInterstitial(AdPlacements.SPLASH_INTERSTITIAL)

                // Wait the minimum splash duration regardless of ad load speed.
                kotlinx.coroutines.delay(MIN_WAIT_MS)

                // Window 5s..8s: show the ad as soon as it is loaded.
                val loaded =
                    withTimeoutOrNull(MAX_WAIT_MS - MIN_WAIT_MS) {
                        adGateway
                            .observeState(AdPlacements.SPLASH_INTERSTITIAL)
                            .first { it == AdState.Loaded }
                    }

                if (loaded != null) {
                    // Show ad; navigation happens after onAdClosed().
                    adShown = true
                    _showAdRequested.value = true
                } else {
                    // Reached 8s without a ready ad — navigate without showing.
                    navigate()
                }
            }
        }

        /**
         * Called by the UI after the interstitial is dismissed. Navigates to the start target.
         */
        fun onAdClosed() {
            if (adShown) {
                navigate()
            }
        }

        private fun navigate() {
            pendingTarget?.let { _startTarget.value = it }
        }

        companion object {
            const val MIN_WAIT_MS = 5_000L
            const val MAX_WAIT_MS = 8_000L
        }
    }

/**
 * Pure routing decision — extracted for unit testing.
 *
 * The language selection screen is part of the first-run flow: it shows only when onboarding has
 * not been completed, then the user continues to Onboarding and finally Home.
 */
internal fun resolveStartTarget(onboardingDone: Boolean): NavTarget = if (!onboardingDone) NavTarget.LanguageSelection else NavTarget.Home
