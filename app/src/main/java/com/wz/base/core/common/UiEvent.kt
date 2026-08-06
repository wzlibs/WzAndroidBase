package com.wz.base.core.common

import kotlinx.coroutines.channels.Channel

/**
 * One-shot UI events (navigate, show snackbar, open dialog) emitted by ViewModels via a
 * [Channel]. Consumed exactly once by the UI layer.
 */
sealed interface UiEvent {
    data object Back : UiEvent

    data class ShowMessage(
        val message: String,
    ) : UiEvent

    data class ShowError(
        val message: String,
    ) : UiEvent

    data object DismissLoading : UiEvent
}
