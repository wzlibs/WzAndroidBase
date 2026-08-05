package com.wz.base.feature.home

import android.view.LayoutInflater
import androidx.activity.viewModels
import com.wz.base.R
import com.wz.base.databinding.ActivityHomeBinding
import com.wz.base.ui.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main screen hosting a single basic content view + Settings entry.
 */
@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding = ActivityHomeBinding.inflate(inflater)

    override fun initListener() {
        binding.toolbar.inflateMenu(R.menu.home_toolbar_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_settings -> {
                    viewModel.openSettings()
                    true
                }

                else -> false
            }
        }
    }
}
