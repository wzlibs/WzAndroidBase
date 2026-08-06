package com.wz.base.core.common

/**
 * Typed application error mapped from network/data-layer failures into a user-facing category.
 * UI maps each variant to a string resource; [Business] carries a server-provided message/code.
 */
sealed interface AppError {
    /** No connectivity / request could not be made. */
    data object Network : AppError

    /** Request timed out. */
    data object Timeout : AppError

    /** Server error (5xx or unexpected non-2xx without a parseable body). */
    data class Server(
        val code: Int,
    ) : AppError

    /** Authentication required or token refresh failed (401/403). */
    data object Auth : AppError

    /** Business/domain error returned by the server, e.g. `{ code, message }`. */
    data class Business(
        val code: Int?,
        val message: String?,
    ) : AppError

    /** Unknown/unhandled failure. */
    data class Unknown(
        val cause: Throwable?,
    ) : AppError

    val userMessage: String?
        get() =
            when (this) {
                is Business -> message
                else -> null
            }
}
