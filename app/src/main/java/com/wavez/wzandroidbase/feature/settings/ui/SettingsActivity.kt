package com.wavez.wzandroidbase.feature.settings.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wavez.base.designsystem.AppTheme
import com.wavez.base.designsystem.EventEffect
import com.wavez.base.designsystem.ScreenScaffold
import com.wavez.base.designsystem.UpdateDialog
import com.wavez.base.designsystem.collectAsUiState
import com.wavez.wzandroidbase.AppLinks
import com.wavez.wzandroidbase.BuildConfig
import com.wavez.wzandroidbase.feature.settings.FeedbackAppEvent
import com.wavez.wzandroidbase.feature.settings.NoUpdateEvent
import com.wavez.wzandroidbase.feature.settings.RateAppEvent
import com.wavez.wzandroidbase.feature.settings.ShareAppEvent
import com.wavez.wzandroidbase.feature.settings.SettingsViewModel
import com.wavez.wzandroidbase.feature.settings.ThemeMode
import com.wavez.wzandroidbase.feature.settings.UpdateAvailableEvent
import com.wavez.wzandroidbase.feature.settings.resolve
import com.wavez.wzandroidbase.ui.LocaleAwareComponentActivity
import com.wavez.wzandroidbase.util.RateShareFeedback
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingsActivity : LocaleAwareComponentActivity() {

    @Inject lateinit var appLinks: AppLinks

    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by viewModel.themeMode.collectAsUiState()
            val localeTag by viewModel.localeTag.collectAsUiState()
            var updateEvent by remember { mutableStateOf<UpdateAvailableEvent?>(null) }
            AppTheme(darkTheme = themeMode.resolve(isSystemInDarkTheme())) {
                RecreateOnLocaleChange(localeTag = localeTag, onRecreate = ::recreate)

                ScreenScaffold { padding ->
                    SettingsScreen(
                        themeMode = themeMode,
                        localeTag = localeTag,
                        onThemeModeSelected = viewModel::selectThemeMode,
                        onLocaleSelected = viewModel::selectLocale,
                        onRate = viewModel::openRate,
                        onShare = viewModel::openShare,
                        onFeedback = viewModel::openFeedback,
                        onCheckForUpdates = viewModel::checkForUpdates,
                        modifier = Modifier.padding(padding),
                    )
                }
                EventEffect(viewModel.events) { event ->
                    when (event) {
                        RateAppEvent -> startActivity(RateShareFeedback.rateIntent(appLinks.playStoreUrl))
                        ShareAppEvent -> startActivity(
                            RateShareFeedback.shareTextIntent("Check out WzAndroidBase!"),
                        )
                        FeedbackAppEvent -> startActivity(RateShareFeedback.feedbackIntent(appLinks.feedbackEmail))
                        is UpdateAvailableEvent -> updateEvent = event
                        NoUpdateEvent -> Toast.makeText(this, "You're up to date", Toast.LENGTH_SHORT).show()
                    }
                }
                updateEvent?.let { event ->
                    UpdateDialog(
                        title = "Update available",
                        message = event.updateInfo.releaseNotes
                            ?: "A new version (${event.updateInfo.latestVersionCode}) of the app is available.",
                        isMandatory = event.updateInfo.isMandatory(BuildConfig.VERSION_CODE),
                        onUpdate = {
                            updateEvent = null
                            startActivity(RateShareFeedback.rateIntent(event.playStoreUrl))
                        },
                        onDismiss = { updateEvent = null },
                    )
                }
            }
        }
    }
}

/** Rebuilds the screen once a user-selected locale has been applied, so strings/resources re-resolve. */
@Composable
private fun RecreateOnLocaleChange(localeTag: String?, onRecreate: () -> Unit) {
    var previous by remember { mutableStateOf(localeTag) }
    LaunchedEffect(localeTag) {
        if (previous != localeTag) {
            previous = localeTag
            onRecreate()
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    localeTag: String?,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onLocaleSelected: (String?) -> Unit,
    onRate: () -> Unit,
    onShare: () -> Unit,
    onFeedback: () -> Unit,
    onCheckForUpdates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)

        SectionTitle("Theme")
        ThemeMode.entries.forEach { mode ->
            RadioRow(
                label = mode.name,
                selected = themeMode == mode,
                onClick = { onThemeModeSelected(mode) },
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        SectionTitle("Language")
        RadioRow(
            label = "System default",
            selected = localeTag == null,
            onClick = { onLocaleSelected(null) },
        )
        RadioRow(
            label = "Tiếng Việt",
            selected = localeTag == "vi",
            onClick = { onLocaleSelected("vi") },
        )
        RadioRow(
            label = "English",
            selected = localeTag == "en",
            onClick = { onLocaleSelected("en") },
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        SectionTitle("Support")
        TextButton(onClick = onRate, modifier = Modifier.fillMaxWidth()) { Text("Rate this app") }
        TextButton(onClick = onShare, modifier = Modifier.fillMaxWidth()) { Text("Share") }
        TextButton(onClick = onFeedback, modifier = Modifier.fillMaxWidth()) { Text("Send feedback") }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        SectionTitle("About")
        TextButton(onClick = onCheckForUpdates, modifier = Modifier.fillMaxWidth()) { Text("Check for updates") }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp, top = 12.dp),
        )
    }
}
