package com.wavez.base.network

import com.wavez.base.common.Logger
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.http.GET

@Serializable
private data class SampleDto(val id: Int, val name: String)

private interface SampleApi {
    @GET("/sample")
    suspend fun getSample(): SampleDto
}

class NetworkFactoryTest {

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
    fun `createJson ignores unknown keys`() {
        val decoded = createJson().decodeFromString(
            SampleDto.serializer(),
            """{"id":1,"name":"a","extra":"ignored"}""",
        )

        assertEquals(SampleDto(1, "a"), decoded)
    }

    @Test
    fun `createOkHttpClient with no tokenProvider has no AuthInterceptor`() {
        assertEquals(0, createOkHttpClient(debugEnabled = false).interceptors.count { it is AuthInterceptor })
    }

    @Test
    fun `createOkHttpClient with tokenProvider adds AuthInterceptor`() {
        assertEquals(
            1,
            createOkHttpClient(debugEnabled = false, tokenProvider = TestTokenProvider).interceptors.count {
                it is AuthInterceptor
            },
        )
    }

    @Test
    fun `createOkHttpClient routes debug logs through Logger`() {
        server.enqueue(MockResponse().setResponseCode(200))
        val logger = RecordingLogger()
        val client = createOkHttpClient(debugEnabled = true, logger = logger)

        client.newCall(okhttp3.Request.Builder().url(server.url("/")).build()).execute().close()

        assertEquals(true, logger.messages.isNotEmpty())
    }

    @Test
    fun `createOkHttpClient redacts the Authorization header value from debug logs`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200))
        val logger = RecordingLogger()
        val client = createOkHttpClient(
            debugEnabled = true,
            tokenProvider = TestTokenProvider,
            tokenPrefix = "Bearer",
            logger = logger,
        )

        client.newCall(okhttp3.Request.Builder().url(server.url("/")).build()).execute().close()

        val logged = logger.messages.joinToString("\n")
        assertEquals(true, logged.contains("Authorization: ██"))
        assertEquals(false, logged.contains("Bearer token"))
    }

    @Test
    fun `createOkHttpClient redacts a non-default authHeaderName from debug logs`() = runTest {
        server.enqueue(MockResponse().setResponseCode(200))
        val logger = RecordingLogger()
        val client = createOkHttpClient(
            debugEnabled = true,
            tokenProvider = TestTokenProvider,
            authHeaderName = "X-Api-Key",
            logger = logger,
        )

        client.newCall(okhttp3.Request.Builder().url(server.url("/")).build()).execute().close()

        val logged = logger.messages.joinToString("\n")
        assertEquals(true, logged.contains("X-Api-Key: ██"))
        assertEquals(false, logged.contains("token"))
    }

    @Test
    fun `createRetrofit end-to-end decodes real JSON over HTTP`() = runTest {
        server.enqueue(MockResponse().setBody("""{"id":42,"name":"widget"}""").setResponseCode(200))
        val retrofit = createRetrofit(server.url("/").toString(), createOkHttpClient(false), createJson())

        assertEquals(SampleDto(42, "widget"), retrofit.create(SampleApi::class.java).getSample())
    }

    private data object TestTokenProvider : TokenProvider {
        override fun currentToken(): String = "token"

        override suspend fun refresh(): String? = null
    }

    private class RecordingLogger : Logger {
        val messages = mutableListOf<String>()

        override fun d(tag: String, message: String) {
            messages += "$tag:$message"
        }

        override fun w(tag: String, message: String) = Unit

        override fun e(tag: String, message: String, throwable: Throwable?) = Unit
    }
}
