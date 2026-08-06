package com.wz.base.feature.home

import android.content.Intent
import android.view.LayoutInflater
import com.wz.base.R
import com.wz.base.core.analytics.AnalyticsEventNames
import com.wz.base.core.analytics.AnalyticsParam
import com.wz.base.core.analytics.AnalyticsTracker
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivityHomeBinding
import com.wz.base.feature.settings.SettingsActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Main screen hosting a single basic content view + Settings entry.
 */
@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    @Inject
    lateinit var analyticsTracker: AnalyticsTracker

    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding = ActivityHomeBinding.inflate(inflater)

    override fun initListener() {
        binding.toolbar.inflateMenu(R.menu.home_toolbar_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
                    analyticsTracker.logEvent(
                        AnalyticsEventNames.BUTTON_CLICK,
                        mapOf(
                            AnalyticsParam.ITEM_ID to "settings",
                            AnalyticsParam.SCREEN_NAME to analyticsScreenName,
                        ),
                    )
                    startActivityWithAd(
                        SettingsActivity,
                        Intent(this, SettingsActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                        },
                    )
                    true
                }

                else -> false
            }
        }
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "home"
    }
}
