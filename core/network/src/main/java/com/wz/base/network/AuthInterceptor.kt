package com.wz.base.network

import com.wz.base.common.Logger
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.util.Optional
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Adds the `Authorization: Bearer <token>` header to every request.
 * On 401 it triggers a single-flight token refresh via [RefreshAuthenticator] and retries once.
 * Both [TokenProvider] and [RefreshAuthenticator] are optional bindings: when absent
 * (e.g. an app without auth), requests pass through unchanged.
 */
@Singleton
class AuthInterceptor
    @Inject
    constructor(
        private val tokenProvider: Optional<TokenProvider>,
        private val refreshAuthenticator: Optional<RefreshAuthenticator>,
        private val logger: Logger,
    ) : Interceptor {
        @Volatile
        private var refreshing = false

        override fun intercept(chain: Interceptor.Chain): Response {
            val original = chain.request()
            val token = runBlocking { tokenProvider.orElse(null)?.accessToken() }
            if (token.isNullOrEmpty()) {
                return chain.proceed(original)
            }

            val requestWithToken =
                original
                    .newBuilder()
                    .header(AUTHORIZATION, "Bearer $token")
                    .build()

            val response = chain.proceed(requestWithToken)
            if (response.code != HTTP_UNAUTHORIZED) {
                return response
            }

            val refreshed = attemptRefresh()
            if (!refreshed) {
                return response
            }

            val newToken = runBlocking { tokenProvider.orElse(null)?.accessToken() } ?: return response
            response.close()
            val retried =
                requestWithToken
                    .newBuilder()
                    .header(AUTHORIZATION, "Bearer $newToken")
                    .build()
            return chain.proceed(retried)
        }

        private fun attemptRefresh(): Boolean {
            if (refreshing) {
                return false
            }
            refreshing = true
            return try {
                runBlocking { refreshAuthenticator.orElse(null)?.refresh() } ?: false
            } catch (e: Throwable) {
                logger.e(TAG, "Token refresh failed", e)
                false
            } finally {
                refreshing = false
            }
        }

        private companion object {
            const val TAG = "AuthInterceptor"
            const val AUTHORIZATION = "Authorization"
            const val HTTP_UNAUTHORIZED = 401
        }
    }

/**
 * Single-flight refresh used by [AuthInterceptor]. Implemented by the app/datastore layer.
 */
interface RefreshAuthenticator {
    suspend fun refresh(): Boolean
}
