package com.wz.base.core.network

import com.wz.base.core.common.ApiResult
import com.wz.base.core.common.Logger
import kotlinx.coroutines.CancellationException

/**
 * Runs a suspend network call and wraps the outcome into [ApiResult], mapping exceptions via
 * [ErrorMapper]. Coroutine cancellation is rethrown and never swallowed.
 */
class SafeApiCaller(
    private val errorMapper: ErrorMapper,
    private val logger: Logger,
) {
    suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> =
        try {
            ApiResult.Success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            val error = errorMapper.mapError(e)
            logger.w(TAG, "safeApiCall failed: ${e.message}", e)
            ApiResult.Error(error)
        }

    private companion object {
        const val TAG = "SafeApiCaller"
    }
}
