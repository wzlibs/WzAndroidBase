package com.wz.base.core.network

/**
 * Network configuration. [baseUrl] defaults to a placeholder; real apps override via BuildConfig.
 */
data class NetworkConfig(
    val baseUrl: String,
    val connectTimeoutSeconds: Long = 30,
    val readTimeoutSeconds: Long = 30,
    val writeTimeoutSeconds: Long = 30,
    val loggingEnabled: Boolean = true,
) {
    companion object {
        const val DEFAULT_BASE_URL = "https://api.example.com/"
    }
}
