package com.wavez.base.network

interface TokenProvider {
    fun currentToken(): String?

    suspend fun refresh(): String?
}
