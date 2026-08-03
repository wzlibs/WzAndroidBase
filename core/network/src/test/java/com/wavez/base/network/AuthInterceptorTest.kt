package com.wavez.base.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `adds Authorization header when token present`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(TestTokenProvider("abc123"), tokenPrefix = "Bearer"))
            .build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        assertEquals("Bearer abc123", server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `does not add Authorization header when token absent`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(TestTokenProvider(null))).build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        assertNull(server.takeRequest().getHeader("Authorization"))
    }

    @Test
    fun `uses a raw token when no prefix is configured`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(TestTokenProvider("api-key"))).build()

        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

        assertEquals("api-key", server.takeRequest().getHeader("Authorization"))
    }

    private class TestTokenProvider(private val token: String?) : TokenProvider {
        override fun currentToken(): String? = token

        override suspend fun refresh(): String? = null
    }
}
