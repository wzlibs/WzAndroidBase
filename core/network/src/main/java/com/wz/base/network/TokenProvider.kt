package com.wz.base.network

import kotlinx.coroutines.flow.Flow

/**
 * Provides auth tokens to the network layer. Implemented in `:core:datastore` (encrypted store)
 * or by the app. Returns null when not logged in.
 */
interface TokenProvider {
    suspend fun accessToken(): String?

    suspend fun refreshToken(): String?

    /**
     * Emits the current access token whenever it changes (login/logout/refresh).
     */
    fun observeAccessToken(): Flow<String?>
}
