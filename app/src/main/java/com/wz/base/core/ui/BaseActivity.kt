package com.wz.base.core.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.wz.base.core.ads.AdGateway
import com.wz.base.core.ads.AdPlacements
import com.wz.base.core.analytics.AppNavigator
import com.wz.base.core.analytics.screen.AnalyticsScreen
import javax.inject.Inject

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    @Inject
    lateinit var adGateway: AdGateway

    @Inject
    lateinit var appNavigator: AppNavigator

    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreate or after onDestroy" }

    protected var savedState: Bundle? = null
        private set

    protected abstract fun onCreateBinding(inflater: LayoutInflater): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedState = savedInstanceState
        _binding = onCreateBinding(layoutInflater)
        setContentView(binding.root)
        setupBackPress()
        initConfig(savedInstanceState)
        initListener()
        initObserver()
    }

    protected open fun initConfig(savedInstanceState: Bundle?) = Unit

    protected open fun initListener() = Unit

    protected open fun initObserver() = Unit

    protected open fun release() = Unit

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (canBack()) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            },
        )
    }

    protected open fun canBack(): Boolean = true

    protected fun executeWithAd(
        placementId: String = AdPlacements.NAVIGATION_INTERSTITIAL,
        action: () -> Unit,
    ) {
        adGateway.showInterstitial(this, placementId, onClose = action)
    }

    /**
     * Navigates to [screen] without an interstitial and logs the screen-view via [AppNavigator].
     * Use this for app-screen navigation when no ad is wanted — **always** logs.
     */
    protected fun navigate(
        screen: AnalyticsScreen,
        intent: Intent,
    ) = appNavigator.navigate(this, screen, intent)

    /**
     * Shows the navigation interstitial first, then navigates + logs the screen-view. Same logging
     * guarantee as [navigate]; the ad only delays the transition.
     */
    protected fun navigateWithAd(
        screen: AnalyticsScreen,
        intent: Intent,
        placementId: String = AdPlacements.NAVIGATION_INTERSTITIAL,
    ) = executeWithAd(placementId) { appNavigator.navigate(this, screen, intent) }

    override fun onDestroy() {
        release()
        super.onDestroy()
        _binding = null
    }
}
