package com.wz.base.feature.home

import android.content.Intent
import android.view.LayoutInflater
import com.wz.base.R
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivityHomeBinding
import com.wz.base.feature.settings.SettingsActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main screen hosting a single basic content view + Settings entry.
 */
@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding = ActivityHomeBinding.inflate(inflater)

    override fun initListener() {
        binding.toolbar.inflateMenu(R.menu.home_toolbar_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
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
