package com.wz.base.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.ads.AdGateway
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.ads.AdState
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.data.local.datastore.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Splash routing + GDPR consent + interstitial ad timing per spec §5.5/§5.6:
 * - requests consent if required for the device's region, then loads the splash and navigation
 *   interstitials (ads are only requested after consent is resolved),
 * - waits a MINIMUM of [MIN_WAIT] (5s),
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
        private val analyticsTracker: AnalyticsTracker,
    ) : ViewModel() {
        private val _startTarget = MutableStateFlow<Boolean?>(null)
        val startTarget: StateFlow<Boolean?> = _startTarget.asStateFlow()

        private val _showAdRequested = MutableStateFlow(false)
        val showAdRequested: StateFlow<Boolean> = _showAdRequested.asStateFlow()

        private val _requestConsent = MutableStateFlow(false)
        val requestConsent: StateFlow<Boolean> = _requestConsent.asStateFlow()

        private var pendingGoHome = false
        private var adShown = false
        private var consentResolved: CompletableDeferred<Unit>? = null

        init {
            runSplash()
        }

        private fun runSplash() {
            viewModelScope.launch {
                pendingGoHome = settingsRepository.onboardingDone.first()
                awaitConsent()
                adGateway.loadInterstitial(AdPlacements.SPLASH_INTERSTITIAL)
                adGateway.loadInterstitial(AdPlacements.NAVIGATION_INTERSTITIAL)

                // Wait the minimum splash duration regardless of ad load speed.
                delay(MIN_WAIT)

                // Window 5s..8s: show the ad as soon as it is loaded.
                val loaded =
                    withTimeoutOrNull(MAX_WAIT - MIN_WAIT) {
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
         * Suspends until [onConsentResolved] is called by the UI. Emits [requestConsent] so the
         * Activity can request consent (needs an `Activity`, which the ViewModel does not have).
         */
        private suspend fun awaitConsent() {
            val deferred = CompletableDeferred<Unit>()
            consentResolved = deferred
            _requestConsent.value = true
            deferred.await()
        }

        /**
         * Called by the UI once GDPR/UMP consent has been requested/resolved (or was not
         * required). Unblocks [runSplash] to proceed with loading the interstitial.
         */
        fun onConsentResolved() {
            analyticsTracker.logEvent(
                AnalyticsEventNames.CONSENT_RESOLVED,
                mapOf(AnalyticsParam.RESULT to "granted"),
            )
            consentResolved?.complete(Unit)
            consentResolved = null
            _requestConsent.value = false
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
            _startTarget.value = pendingGoHome
        }

        companion object {
            val MIN_WAIT: Duration = 5.seconds
            val MAX_WAIT: Duration = 8.seconds
        }
    }
