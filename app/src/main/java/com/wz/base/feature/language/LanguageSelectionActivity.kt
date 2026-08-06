package com.wz.base.feature.language

import android.content.Intent
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.ui.BaseActivity
import com.wz.base.core.ui.LocaleDelegate
import com.wz.base.databinding.ActivityLanguageSelectionBinding
import com.wz.base.feature.onboarding.OnboardingActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * First-launch language picker, rendered from [LanguageCatalog.languages]. A project inheriting
 * this base only edits that list; the flag + label rows and the title/Next header work as-is.
 */
@AndroidEntryPoint
class LanguageSelectionActivity : BaseActivity<ActivityLanguageSelectionBinding>() {
    private val viewModel: LanguageSelectionViewModel by viewModels()

    private var selectedCode: String = LanguageCatalog.languages.first().code

    private val adapter = LanguageAdapter(::onLanguageClick)

    override fun onCreateBinding(inflater: LayoutInflater): ActivityLanguageSelectionBinding =
        ActivityLanguageSelectionBinding
            .inflate(inflater)

    override fun initListener() {
        binding.rvLanguages.layoutManager = LinearLayoutManager(this)
        binding.rvLanguages.adapter = adapter
        adapter.submitList(LanguageCatalog.languages)
        adapter.setSelected(selectedCode)

        binding.btnNext.setOnClickListener {
            viewModel.next(selectedCode)
            LocaleDelegate.apply(selectedCode)
            startActivityWithAd(
                OnboardingActivity,
                Intent(this, OnboardingActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                },
            )
        }
    }

    private fun onLanguageClick(language: Language) {
        selectedCode = language.code
        adapter.setSelected(language.code)
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "language_selection"
    }
}
