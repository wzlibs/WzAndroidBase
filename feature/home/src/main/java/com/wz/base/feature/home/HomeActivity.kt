package com.wz.base.feature.home

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.wz.base.feature.home.databinding.ActivityHomeBinding
import com.wz.base.ui.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding = ActivityHomeBinding.inflate(inflater)

    override fun onViewCreated(savedInstanceState: Bundle?) {
        super.onViewCreated(savedInstanceState)

        val navHost =
            supportFragmentManager
                .findFragmentById(binding.navHostFragment.id) as NavHostFragment
        binding.bottomNavigation.setupWithNavController(navHost.navController)

        binding.toolbar.inflateMenu(com.wz.base.feature.home.R.menu.home_toolbar_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                com.wz.base.feature.home.R.id.action_settings -> {
                    viewModel.openSettings()
                    true
                }

                com.wz.base.feature.home.R.id.action_logout -> {
                    viewModel.logout()
                    true
                }

                else -> false
            }
        }
    }
}
