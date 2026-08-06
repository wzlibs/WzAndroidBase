package com.wz.base.feature.settings

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import com.wz.base.R
import com.wz.base.core.analytics.screen.AnalyticsScreen
import com.wz.base.core.data.local.datastore.SettingsRepository
import com.wz.base.core.ui.BaseActivity
import com.wz.base.core.ui.LocaleDelegate
import com.wz.base.core.ui.SnackbarHelper
import com.wz.base.databinding.ActivitySettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsActivity : BaseActivity<ActivitySettingsBinding>() {
    private val viewModel: SettingsViewModel by viewModels()
    private val adapter = SettingsAdapter(::onRowClick)

    override fun onCreateBinding(inflater: LayoutInflater): ActivitySettingsBinding = ActivitySettingsBinding.inflate(inflater)

    override fun initListener() {
        binding.recyclerView.adapter = adapter
        viewModel.setAppVersion(appVersionName())
        refreshRows()
    }

    override fun initObserver() {
        lifecycleScope.launch {
            viewModel.themeMode.collect { refreshRows() }
        }
        lifecycleScope.launch {
            viewModel.localeTag.collect { refreshRows() }
        }
        lifecycleScope.launch {
            viewModel.appVersion.collect { refreshRows() }
        }
        lifecycleScope.launch {
            viewModel.updateStatus.collect { status ->
                status?.let { showUpdateDialog(it) }
            }
        }
        lifecycleScope.launch {
            viewModel.ratePromptAllowed.collect { allowed ->
                if (allowed) showRateDialog()
            }
        }
    }

    private fun showUpdateDialog(status: com.wz.base.core.update.UpdateStatus) {
        when (status) {
            com.wz.base.core.update.UpdateStatus.UpToDate ->
                SnackbarHelper.show(
                    this,
                    getString(R.string.settings_up_to_date),
                )

            is com.wz.base.core.update.UpdateStatus.Available ->
                androidx.appcompat.app.AlertDialog
                    .Builder(this)
                    .setTitle(R.string.settings_update_available)
                    .setMessage(
                        getString(R.string.settings_update_message, status.latestVersion),
                    ).setPositiveButton(R.string.settings_update_now) { _, _ ->
                        openUrl(status.url)
                    }.setNegativeButton(android.R.string.cancel, null)
                    .show()

            is com.wz.base.core.update.UpdateStatus.Required ->
                androidx.appcompat.app.AlertDialog
                    .Builder(this)
                    .setTitle(R.string.settings_update_required)
                    .setMessage(
                        getString(R.string.settings_update_message, status.latestVersion),
                    ).setCancelable(false)
                    .setPositiveButton(R.string.settings_update_now) { _, _ ->
                        openUrl(status.url)
                    }.show()
        }
    }

    private fun refreshRows() {
        val themeLabel =
            when (viewModel.themeMode.value) {
                SettingsRepository.THEME_LIGHT -> getString(R.string.settings_theme_light)
                SettingsRepository.THEME_DARK -> getString(R.string.settings_theme_dark)
                else -> getString(R.string.settings_theme_system)
            }
        val localeLabel =
            when (viewModel.localeTag.value) {
                SettingsRepository.LOCALE_VI -> getString(R.string.settings_language_vietnamese)
                SettingsRepository.LOCALE_EN -> getString(R.string.settings_language_english)
                else -> getString(R.string.settings_language_system)
            }
        adapter.submitList(
            listOf(
                SettingRow("theme", R.string.settings_theme, themeLabel),
                SettingRow("language", R.string.settings_language, localeLabel),
                SettingRow("check_update", R.string.settings_check_update),
                SettingRow("rate", R.string.settings_rate_app),
                SettingRow("terms", R.string.settings_terms),
                SettingRow("privacy", R.string.settings_privacy),
                SettingRow("version", R.string.settings_version, viewModel.appVersion.value),
            ),
        )
    }

    private fun onRowClick(row: SettingRow) {
        viewModel.onRowClicked(row.id)
        when (row.id) {
            "theme" -> showThemeDialog()
            "language" -> showLanguageDialog()
            "check_update" -> viewModel.checkForUpdates()
            "rate" -> viewModel.requestRatePrompt()
            "terms" -> {
                viewModel.logExternalLinkOpen(row.id)
                openUrl(TERMS_URL)
            }
            "privacy" -> {
                viewModel.logExternalLinkOpen(row.id)
                openUrl(PRIVACY_URL)
            }
        }
    }

    private fun showThemeDialog() {
        val options =
            arrayOf(
                getString(R.string.settings_theme_system),
                getString(R.string.settings_theme_light),
                getString(R.string.settings_theme_dark),
            )
        androidx.appcompat.app.AlertDialog
            .Builder(this)
            .setTitle(R.string.settings_theme)
            .setItems(options) { _, which ->
                val mode =
                    when (which) {
                        0 -> SettingsRepository.THEME_SYSTEM
                        1 -> SettingsRepository.THEME_LIGHT
                        else -> SettingsRepository.THEME_DARK
                    }
                viewModel.setThemeMode(mode)
                applyTheme(mode)
            }.show()
    }

    private fun applyTheme(mode: String) {
        val nightMode =
            when (mode) {
                SettingsRepository.THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                SettingsRepository.THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    private fun showLanguageDialog() {
        val options =
            arrayOf(
                getString(R.string.settings_language_system),
                getString(R.string.settings_language_english),
                getString(R.string.settings_language_vietnamese),
            )
        androidx.appcompat.app.AlertDialog
            .Builder(this)
            .setTitle(R.string.settings_language)
            .setItems(options) { _, which ->
                val tag =
                    when (which) {
                        0 -> SettingsRepository.LOCALE_SYSTEM
                        1 -> SettingsRepository.LOCALE_EN
                        else -> SettingsRepository.LOCALE_VI
                    }
                viewModel.setLocaleTag(tag)
                LocaleDelegate.apply(tag)
            }.show()
    }

    private fun showRateDialog() {
        androidx.appcompat.app.AlertDialog
            .Builder(this)
            .setTitle(R.string.settings_rate_app)
            .setMessage(R.string.settings_rate_app)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun appVersionName(): String =
        runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName ?: ""
        }.getOrDefault("")

    private fun openUrl(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }

    companion object : AnalyticsScreen {
        override val analyticsScreenName = "settings"

        const val TERMS_URL = "https://example.com/terms"
        const val PRIVACY_URL = "https://example.com/privacy"
    }
}
