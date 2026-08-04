package com.wz.base.feature.auth.data

import com.wz.base.network.ApiResponse
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Auth API contract. Endpoints are placeholders — a real app replaces the URLs with its backend.
 */
interface AuthApi {
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest,
    ): ApiResponse<AuthResponse>

    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequest,
    ): ApiResponse<AuthResponse>
}

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
)

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
)

@Serializable
data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: UserDto? = null,
)

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
)
