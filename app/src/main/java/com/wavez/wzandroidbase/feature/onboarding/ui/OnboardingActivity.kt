package com.wavez.wzandroidbase.feature.onboarding.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wavez.base.designsystem.AppTheme
import com.wavez.base.designsystem.EventEffect
import com.wavez.base.designsystem.ScreenScaffold
import com.wavez.base.designsystem.collectAsUiState
import com.wavez.wzandroidbase.feature.onboarding.OnboardingDoneEvent
import com.wavez.wzandroidbase.feature.onboarding.OnboardingViewModel
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.feature.settings.resolve
import com.wavez.wzandroidbase.ui.LocaleAwareComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingActivity : LocaleAwareComponentActivity() {

    @Inject lateinit var settingsRepository: SettingsRepository

    private val viewModel: OnboardingViewModel by viewModels()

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
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Welcome to WzAndroidBase",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = "A battery-included Android base app: ads, billing, settings, onboarding.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                        Button(
                            onClick = viewModel::finish,
                            modifier = Modifier.padding(top = 32.dp),
                        ) {
                            Text("Get started")
                        }
                        TextButton(onClick = viewModel::skip, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Skip")
                        }
                    }
                }
                EventEffect(viewModel.events) { event ->
                    if (event is OnboardingDoneEvent) finish()
                }
            }
        }
    }
}
