package com.wz.base.feature.home

import android.content.Intent
import android.view.LayoutInflater
import com.wz.base.R
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivityHomeBinding
import com.wz.base.feature.contentlist.ContentListActivity
import com.wz.base.feature.premium.PremiumActivity
import com.wz.base.feature.settings.SettingsActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main screen hosting a single basic content view + Settings entry.
 */
@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding =
        ActivityHomeBinding.inflate(inflater)

    override fun initListener() {
        binding.btnNavigateToContentList.setOnClickListener {
            navigate(ContentListActivity, Intent(this, ContentListActivity::class.java))
        }

        binding.btnNavigateToPremiumScreen.setOnClickListener {
            navigate(PremiumActivity, Intent(this, PremiumActivity::class.java))
        }

        binding.toolbar.inflateMenu(R.menu.home_toolbar_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
                    navigateWithAd(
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

        binding.btnNavigateToPremiumScreen.setOnClickListener {
            navigateWithAd(
                PremiumActivity,
                Intent(this, PremiumActivity::class.java)
            )
        }

    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "home"
    }
}
