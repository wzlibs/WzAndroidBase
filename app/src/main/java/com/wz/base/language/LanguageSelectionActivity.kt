package com.wz.base.language

import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.wz.base.databinding.ActivityLanguageSelectionBinding
import com.wz.base.ui.BaseActivity
import com.wz.base.ui.LocaleDelegate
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
        }
    }

    private fun onLanguageClick(language: Language) {
        selectedCode = language.code
        adapter.setSelected(language.code)
    }
}
