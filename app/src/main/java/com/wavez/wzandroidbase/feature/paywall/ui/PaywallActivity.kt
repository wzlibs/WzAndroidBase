package com.wavez.wzandroidbase.feature.paywall.ui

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wavez.base.billing.EntitlementRepository
import com.wavez.base.billing.EntitlementState
import com.wavez.base.designsystem.AppTheme
import com.wavez.base.designsystem.EventEffect
import com.wavez.base.designsystem.ScreenScaffold
import com.wavez.base.designsystem.collectAsUiState
import com.wavez.wzandroidbase.feature.paywall.PaywallClosedEvent
import com.wavez.wzandroidbase.feature.paywall.PaywallViewModel
import com.wavez.wzandroidbase.feature.paywall.PurchaseRequestedEvent
import com.wavez.wzandroidbase.feature.settings.SettingsRepository
import com.wavez.wzandroidbase.feature.settings.resolve
import com.wavez.wzandroidbase.ui.LocaleAwareComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PaywallActivity : LocaleAwareComponentActivity() {

    @Inject lateinit var entitlementRepository: EntitlementRepository
    @Inject lateinit var settingsRepository: SettingsRepository

    private val viewModel: PaywallViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeMode by settingsRepository.themeMode.collectAsUiState()
            val state by viewModel.state.collectAsUiState()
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
                            text = "Unlock Premium",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                        Text(
                            text = when (state) {
                                is EntitlementState.Premium -> "You are premium — enjoy the app ad-free."
                                is EntitlementState.Unknown, is EntitlementState.Free ->
                                    "Subscribe once to remove all ads and unlock everything."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 16.dp),
                        )
                        if (state is EntitlementState.Premium) {
                            Button(onClick = { finish() }, modifier = Modifier.padding(top = 32.dp)) {
                                Text("Done")
                            }
                        } else {
                            Button(
                                onClick = viewModel::purchase,
                                modifier = Modifier.padding(top = 32.dp),
                            ) {
                                Text("Subscribe")
                            }
                            OutlinedButton(
                                onClick = viewModel::restore,
                                modifier = Modifier.padding(top = 8.dp),
                            ) {
                                Text("Restore purchases")
                            }
                        }
                    }
                }
                EventEffect(viewModel.events) { event ->
                    when (event) {
                        is PurchaseRequestedEvent -> entitlementRepository.purchase(this, event.productId)
                        PaywallClosedEvent -> finish()
                    }
                }
            }
        }
    }
}
