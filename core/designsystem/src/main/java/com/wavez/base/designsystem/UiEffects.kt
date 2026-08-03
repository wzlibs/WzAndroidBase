package com.wavez.base.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.wavez.base.common.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun <T> StateFlow<T>.collectAsUiState(): State<T> = collectAsStateWithLifecycle()

/**
 * Collects [events] only while [lifecycleOwner] is at least STARTED, matching the pattern used
 * by `BaseActivity.collectEvents`/`BaseFragment.collectEvents`. Extracted from [EventEffect] so
 * the lifecycle-gating behavior can be exercised in a plain unit test without a Compose host.
 */
internal suspend fun collectEventsWhileStarted(
    lifecycleOwner: LifecycleOwner,
    events: Flow<UiEvent>,
    onEvent: (UiEvent) -> Unit,
) {
    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        events.collect { onEvent(it) }
    }
}

@Composable
fun EventEffect(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(events, lifecycleOwner) {
        collectEventsWhileStarted(lifecycleOwner, events) { currentOnEvent(it) }
    }
}
