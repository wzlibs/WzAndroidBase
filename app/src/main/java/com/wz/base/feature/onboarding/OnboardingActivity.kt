package com.wz.base.feature.onboarding

import android.content.Intent
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.wz.base.R
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.databinding.ActivityOnboardingBinding
import com.wz.base.feature.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingActivity : BaseActivity<ActivityOnboardingBinding>() {
    private val viewModel: OnboardingViewModel by viewModels()

    override fun onCreateBinding(inflater: LayoutInflater): ActivityOnboardingBinding = ActivityOnboardingBinding.inflate(inflater)

    override fun initListener() {
        binding.viewPager.adapter = OnboardingPagerAdapter(this)

        binding.btnSkip.setOnClickListener {
            viewModel.skip()
            goToHome()
        }

        binding.btnNext.setOnClickListener {
            val lastPage = ONBOARDING_PAGE_COUNT - 1
            if (viewModel.currentPage.value < lastPage) {
                viewModel.onNextClicked()
                binding.viewPager.setCurrentItem(viewModel.currentPage.value + 1, true)
            } else {
                viewModel.getStarted()
                goToHome()
            }
        }

        binding.viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    viewModel.onPageSelected(position)
                    val last = position == ONBOARDING_PAGE_COUNT - 1
                    binding.btnNext.text =
                        getString(
                            if (last) R.string.onboarding_get_started else R.string.onboarding_next,
                        )
                    binding.btnSkip.visibility =
                        if (last) android.view.View.GONE else android.view.View.VISIBLE
                }
            },
        )
    }

    private fun goToHome() {
        startActivityWithAd(
            HomeActivity,
            Intent(this, HomeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            },
        )
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "onboarding"

        private const val ONBOARDING_PAGE_COUNT = 3
    }
}
