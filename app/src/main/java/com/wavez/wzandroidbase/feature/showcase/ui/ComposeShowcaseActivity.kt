package com.wavez.wzandroidbase.feature.showcase.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wavez.base.common.Navigator
import com.wavez.base.designsystem.AppTheme
import com.wavez.base.designsystem.EventEffect
import com.wavez.base.designsystem.ScreenScaffold
import com.wavez.base.designsystem.collectAsUiState
import com.wavez.wzandroidbase.feature.showcase.NavigateShowcaseEvent
import com.wavez.wzandroidbase.feature.showcase.ShowcaseViewModel
import com.wavez.wzandroidbase.ui.LocaleAwareComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ComposeShowcaseActivity : LocaleAwareComponentActivity() {
    @Inject lateinit var navigator: Navigator
    private val viewModel: ShowcaseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val state = viewModel.state.collectAsUiState()
            AppTheme {
                ScreenScaffold { padding ->
                    Column(modifier = Modifier.padding(padding).padding(24.dp)) {
                        Text(state.value.title)
                        Text(state.value.description, modifier = Modifier.padding(top = 8.dp))
                        Text("Jetpack Compose", modifier = Modifier.padding(top = 16.dp))
                        Button(onClick = viewModel::openView, modifier = Modifier.padding(top = 16.dp)) {
                            Text("Open View showcase")
                        }
                    }
                }
                EventEffect(viewModel.events) { event ->
                    if (event is NavigateShowcaseEvent) navigator.navigate(event.target)
                }
            }
        }
    }
}
