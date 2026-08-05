package com.wz.base.feature.splash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.wz.base.ads.AdGateway
import com.wz.base.ads.AdPlacements
import com.wz.base.common.NavTarget
import com.wz.base.common.Navigator
import com.wz.base.feature.splash.databinding.ActivitySplashBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Entry activity. Shows a custom splash view while the splash interstitial loads (spec §5.5),
 * then routes to LanguageSelection/Home via [Navigator].
 */
@AndroidEntryPoint
class SplashActivity : ComponentActivity() {
    @Inject
    lateinit var navigator: Navigator

    @Inject
    lateinit var adGateway: AdGateway

    private val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(ActivitySplashBinding.inflate(layoutInflater).root)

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
                viewModel.startTarget.collect { target ->
                    target?.let { navigate(it) }
                }
            }
        }
    }

    private fun showInterstitialAd() {
        adGateway.showInterstitial(this, AdPlacements.SPLASH_INTERSTITIAL) {
            viewModel.onAdClosed()
        }
    }

    private fun navigate(target: NavTarget) {
        navigator.navigate(target)
        finish()
    }
}
