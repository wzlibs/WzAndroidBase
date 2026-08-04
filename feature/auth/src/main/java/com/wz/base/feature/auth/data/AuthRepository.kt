package com.wz.base.feature.auth.data

import com.wz.base.common.ApiResult
import com.wz.base.common.AppError
import com.wz.base.datastore.AuthPreferences
import com.wz.base.network.ApiResponse
import com.wz.base.network.SafeApiCaller
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Auth domain repository: login/register via [AuthApi], persisting the session via
 * [AuthPreferences]. UI never touches [AuthApi] or [AuthPreferences] directly.
 */
@Singleton
class AuthRepository
    @Inject
    constructor(
        retrofit: Retrofit,
        private val authPreferences: AuthPreferences,
        private val safeApiCaller: SafeApiCaller,
    ) {
        private val authApi = retrofit.create(AuthApi::class.java)

        suspend fun login(
            email: String,
            password: String,
        ): ApiResult<Unit> =
            safeApiCaller
                .safeApiCall {
                    authApi.login(LoginRequest(email, password))
                }.flatMapSession()

        suspend fun register(
            name: String,
            email: String,
            password: String,
        ): ApiResult<Unit> =
            safeApiCaller
                .safeApiCall {
                    authApi.register(RegisterRequest(name, email, password))
                }.flatMapSession()

        suspend fun logout() {
            authPreferences.clearSession()
        }

        private fun ApiResult<ApiResponse<AuthResponse>>.flatMapSession(): ApiResult<Unit> =
            when (this) {
                is ApiResult.Error -> this
                is ApiResult.Success -> {
                    val response = data
                    if (!response.isSuccess) {
                        ApiResult.Error(
                            AppError.Business(
                                code = response.code.takeIf { it != 0 },
                                message = response.message,
                            ),
                        )
                    } else {
                        val auth = response.data
                        if (auth == null) {
                            ApiResult.Error(AppError.Business(null, "Empty auth response"))
                        } else {
                            authPreferences.saveSession(auth.accessToken, auth.refreshToken)
                            ApiResult.Success(Unit)
                        }
                    }
                }
            }
    }
