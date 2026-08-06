package com.wz.base.core.common

/**
 * Generic UI state emitted by ViewModels into a [kotlinx.coroutines.flow.StateFlow].
 * [Error] carries a user-facing message plus an optional retry callback.
 */
sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>

    data object Loading : UiState<Nothing>

    data class Success<T>(
        val data: T,
    ) : UiState<T>

    data class Error(
        val message: String,
        val retry: (() -> Unit)? = null,
    ) : UiState<Nothing>

    val isLoading: Boolean
        get() = this is Loading

    fun getDataOrNull(): T? = (this as? Success)?.data
}
