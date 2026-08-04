package com.wz.base.feature.home

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import com.wz.base.feature.home.databinding.ActivityHomeBinding
import com.wz.base.feature.home.ui.HomeFragment
import com.wz.base.feature.home.ui.MoreFragment
import com.wz.base.feature.home.ui.ProfileFragment
import com.wz.base.ui.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main screen hosting tab fragments via classic [FragmentManager] show/hide.
 */
@AndroidEntryPoint
class HomeActivity : BaseActivity<ActivityHomeBinding>() {
    private val viewModel: HomeViewModel by viewModels()

    private val homeFragment by lazy { HomeFragment() }
    private val profileFragment by lazy { ProfileFragment() }
    private val moreFragment by lazy { MoreFragment() }

    override fun onCreateBinding(inflater: LayoutInflater): ActivityHomeBinding = ActivityHomeBinding.inflate(inflater)

    override fun onViewCreated(savedInstanceState: Bundle?) {
        super.onViewCreated(savedInstanceState)

        if (savedInstanceState == null) {
            showTab(homeFragment)
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tab_home -> {
                    showTab(homeFragment)
                    true
                }

                R.id.tab_profile -> {
                    showTab(profileFragment)
                    true
                }

                R.id.tab_more -> {
                    showTab(moreFragment)
                    true
                }

                else -> false
            }
        }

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

    private fun showTab(fragment: Fragment) {
        val fm = supportFragmentManager
        val transaction = fm.beginTransaction()

        listOf(homeFragment, profileFragment, moreFragment).forEach { candidate ->
            if (candidate !== fragment) {
                transaction.hide(candidate)
            }
        }

        if (fragment.isAdded) {
            transaction.show(fragment)
        } else {
            transaction.add(R.id.fragmentContainer, fragment)
        }
        transaction.commit()
    }
}
