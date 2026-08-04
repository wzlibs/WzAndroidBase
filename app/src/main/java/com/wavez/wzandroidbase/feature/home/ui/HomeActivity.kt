package com.wavez.wzandroidbase.feature.home.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wavez.base.common.Navigator
import com.wavez.base.designsystem.AppTheme
import com.wavez.base.designsystem.EventEffect
import com.wavez.base.designsystem.ScreenScaffold
import com.wavez.base.designsystem.collectAsUiState
import com.wavez.wzandroidbase.feature.home.NavigateHomeEvent
import com.wavez.wzandroidbase.feature.home.HomeViewModel
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.feature.settings.resolve
import com.wavez.wzandroidbase.ui.LocaleAwareComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeActivity : LocaleAwareComponentActivity() {

    @Inject lateinit var navigator: Navigator
    @Inject lateinit var settingsRepository: SettingsRepository

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by settingsRepository.themeMode.collectAsUiState()
            AppTheme(darkTheme = themeMode.resolve(isSystemInDarkTheme())) {
                ScreenScaffold { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),
                    ) {
                        Text(
                            text = "WzAndroidBase",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = "A hybrid base app: architecture template + battery-included starter.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                        ActionButton(text = "Settings", onClick = viewModel::openSettings)
                        ActionButton(text = "Onboarding", onClick = viewModel::openOnboarding)
                        ActionButton(text = "Unlock premium", onClick = viewModel::openPaywall)
                        ActionButton(text = "View showcase", onClick = viewModel::openViewShowcase)
                        ActionButton(text = "Compose showcase", onClick = viewModel::openComposeShowcase)
                    }
                }
                EventEffect(viewModel.events) { event ->
                    if (event is NavigateHomeEvent) navigator.navigate(event.target)
                }
            }
        }
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
        Text(text)
    }
}
