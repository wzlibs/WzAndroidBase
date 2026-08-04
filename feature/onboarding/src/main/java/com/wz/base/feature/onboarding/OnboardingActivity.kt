package com.wz.base.feature.onboarding

import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.viewpager2.widget.ViewPager2
import com.wz.base.feature.onboarding.databinding.ActivityOnboardingBinding
import com.wz.base.ui.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingActivity : BaseActivity<ActivityOnboardingBinding>() {
    private val viewModel: OnboardingViewModel by viewModels()

    override fun onCreateBinding(inflater: LayoutInflater): ActivityOnboardingBinding = ActivityOnboardingBinding.inflate(inflater)

    override fun initView() {
        binding.viewPager.adapter = OnboardingPagerAdapter(this)
    }

    override fun initListener() {
        binding.btnSkip.setOnClickListener { viewModel.skip() }

        binding.btnNext.setOnClickListener {
            val lastPage = ONBOARDING_PAGE_COUNT - 1
            if (viewModel.currentPage.value < lastPage) {
                binding.viewPager.setCurrentItem(viewModel.currentPage.value + 1, true)
            } else {
                viewModel.getStarted()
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

    private companion object {
        const val ONBOARDING_PAGE_COUNT = 3
    }
}
