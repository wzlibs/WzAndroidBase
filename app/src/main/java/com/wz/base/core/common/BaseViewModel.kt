package com.wz.base.core.common

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel exposing:
 * - [uiState]: immutable [StateFlow] of [UiState]
 * - [events]: one-shot [UiEvent]s via a buffered [Channel]
 *
 * Subclasses set state via [setState] and post events via [sendEvent]; both are main-safe.
 */
abstract class BaseViewModel<T> : ViewModel() {
    private val _uiState = MutableStateFlow<UiState<T>>(UiState.Idle)
    val uiState: StateFlow<UiState<T>> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private val _loading = MutableSharedFlow<Boolean>(replay = 0, extraBufferCapacity = 1)
    val loading: Flow<Boolean> = _loading.asSharedFlow()

    protected val currentState: UiState<T>
        get() = _uiState.value

    protected fun setState(state: UiState<T>) {
        _uiState.value = state
    }

    protected fun setLoading(loading: Boolean) {
        _loading.tryEmit(loading)
    }

    protected fun sendEvent(event: UiEvent) {
        _events.trySend(event)
    }

    protected fun launch(block: suspend () -> Unit) {
        viewModelScope.launch {
            block()
        }
    }
}
