package com.wavez.base.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wavez.base.common.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun <T> StateFlow<T>.collectAsUiState(): State<T> = collectAsStateWithLifecycle()

@Composable
fun EventEffect(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit) {
    LaunchedEffect(events) { events.collect(onEvent) }
}
