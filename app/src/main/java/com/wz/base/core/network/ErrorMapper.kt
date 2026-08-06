package com.wz.base.core.network

import com.wz.base.core.common.AppError
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Maps thrown network-layer exceptions into typed [AppError]s.
 * Handles OkHttp/Retrofit exceptions plus the `{ code, message }` business envelope.
 */
@Singleton
class ErrorMapper
    @Inject
    constructor(
        private val json: Json,
    ) {
        fun mapError(throwable: Throwable): AppError =
            when (throwable) {
                is UnknownHostException -> AppError.Network
                is SocketTimeoutException -> AppError.Timeout
                is IOException -> AppError.Network
                is HttpException -> mapHttpException(throwable)
                else -> AppError.Unknown(throwable)
            }

        private fun mapHttpException(e: HttpException): AppError {
            val code = e.code()
            if (code == HTTP_UNAUTHORIZED || code == HTTP_FORBIDDEN) {
                return AppError.Auth
            }
            if (code in HTTP_SERVER_ERROR_RANGE) {
                return AppError.Server(code)
            }
            return e.parseBusinessError() ?: AppError.Server(code)
        }

        private fun HttpException.parseBusinessError(): AppError.Business? {
            val body = response()?.errorBody()?.string() ?: return null
            return runCatching {
                json.decodeFromString<ApiErrorBody>(body)
            }.getOrNull()?.let { AppError.Business(it.code, it.message) }
        }

        private companion object {
            const val HTTP_UNAUTHORIZED = 401
            const val HTTP_FORBIDDEN = 403
            val HTTP_SERVER_ERROR_RANGE = 500..599
        }
    }

@kotlinx.serialization.Serializable
private data class ApiErrorBody(
    val code: Int? = null,
    val message: String? = null,
)
