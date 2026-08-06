package com.wz.base.core.common

/**
 * Generic wrapper for the result of an operation that can fail.
 * [Success] carries the value, [Error] carries the mapped [AppError].
 * Helper functions are top-level extensions so they stay inlinable.
 */
sealed interface ApiResult<out T> {
    data class Success<T>(
        val data: T,
    ) : ApiResult<T>

    data class Error(
        val error: AppError,
    ) : ApiResult<Nothing>
}

val <T> ApiResult<T>.isSuccess: Boolean
    get() = this is ApiResult.Success

fun <T> ApiResult<T>.getOrNull(): T? = (this as? ApiResult.Success)?.data

inline fun <T> ApiResult<T>.getOrElse(default: () -> T): T =
    when (this) {
        is ApiResult.Success -> data
        is ApiResult.Error -> default()
    }

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> =
    when (this) {
        is ApiResult.Success -> ApiResult.Success(transform(data))
        is ApiResult.Error -> this
    }

fun <T> T.asSuccess(): ApiResult<T> = ApiResult.Success(this)

fun AppError.asError(): ApiResult<Nothing> = ApiResult.Error(this)
