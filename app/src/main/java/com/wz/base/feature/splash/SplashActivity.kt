package com.wz.base.feature.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivitySplashBinding
import com.wz.base.feature.home.HomeActivity
import com.wz.base.feature.language.LanguageSelectionActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

// Lint's CustomSplashScreen check flags any Activity named "*SplashActivity*" purely by
// name, without checking whether installSplashScreen() (below) is already used correctly.
@SuppressLint("CustomSplashScreen")
@AndroidEntryPoint
class SplashActivity : BaseActivity<ActivitySplashBinding>() {
    private val viewModel: SplashViewModel by viewModels()

    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
    }

    override fun onCreateBinding(inflater: LayoutInflater): ActivitySplashBinding = ActivitySplashBinding.inflate(inflater)

    override fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.requestConsent.collect { shouldRequest ->
                    if (shouldRequest) {
                        adGateway.requestConsentIfNeeded(this@SplashActivity) {
                            viewModel.onConsentResolved()
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.showAdRequested.collect { shouldShow ->
                    if (shouldShow) {
                        showInterstitialAd()
                    }
                }
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.startTarget.collect { goHome ->
                    goHome?.let { navigate(it) }
                }
            }
        }
    }

    private fun showInterstitialAd() {
        analyticsTracker.logEvent(
            AnalyticsEventNames.AD_REQUESTED,
            mapOf(AnalyticsParam.PLACEMENT_ID to AdPlacements.SPLASH_INTERSTITIAL),
        )
        adGateway.showInterstitial(this, AdPlacements.SPLASH_INTERSTITIAL) {
            analyticsTracker.logEvent(
                AnalyticsEventNames.AD_CLOSED,
                mapOf(AnalyticsParam.PLACEMENT_ID to AdPlacements.SPLASH_INTERSTITIAL),
            )
            viewModel.onAdClosed()
        }
    }

    private fun navigate(goHome: Boolean) {
        val targetClass = if (goHome) HomeActivity::class.java else LanguageSelectionActivity::class.java
        val targetScreen: AnalyticsScreen = if (goHome) HomeActivity else LanguageSelectionActivity
        appNavigator.navigate(
            this,
            targetScreen,
            Intent(this, targetClass).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            },
        )
        finish()
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "splash"
    }
}
