package com.wz.base.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Generic API response envelope: `{ code, message, data }`.
 * `code == 0` (or 200) means success; any other value is a business error.
 */
@Serializable
data class ApiResponse<T>(
    @SerialName("code") val code: Int = 0,
    @SerialName("message") val message: String? = null,
    @SerialName("data") val data: T? = null,
) {
    val isSuccess: Boolean
        get() = code == SUCCESS_CODE || code == HTTP_OK_CODE

    private companion object {
        const val SUCCESS_CODE = 0
        const val HTTP_OK_CODE = 200
    }
}
