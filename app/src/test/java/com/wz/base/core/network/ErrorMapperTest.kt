package com.wz.base.core.network

import com.wz.base.core.common.AppError
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class ErrorMapperTest {
    private val mapper = ErrorMapper(Json { ignoreUnknownKeys = true })

    private fun httpError(
        code: Int,
        body: String = "",
    ): HttpException = HttpException(Response.error<Any>(code, body.toResponseBody("application/json".toMediaType())))

    @Test
    fun `maps 401 to Auth`() {
        val error = mapper.mapError(httpError(401))
        assertTrue(error is AppError.Auth)
    }

    @Test
    fun `maps 403 to Auth`() {
        val error = mapper.mapError(httpError(403))
        assertTrue(error is AppError.Auth)
    }

    @Test
    fun `maps 500 to Server`() {
        val error = mapper.mapError(httpError(500))
        assertEquals(AppError.Server(500), error)
    }

    @Test
    fun `maps 4xx with business envelope to Business`() {
        val body = """{"code": 1001, "message": "Invalid credentials"}"""
        val error = mapper.mapError(httpError(400, body))
        assertEquals(AppError.Business(1001, "Invalid credentials"), error)
    }

    @Test
    fun `maps timeout to Timeout`() {
        val error = mapper.mapError(java.net.SocketTimeoutException("timeout"))
        assertTrue(error is AppError.Timeout)
    }

    @Test
    fun `maps unknown host to Network`() {
        val error = mapper.mapError(java.net.UnknownHostException("host"))
        assertTrue(error is AppError.Network)
    }

    @Test
    fun `maps generic io exception to Network`() {
        val error = mapper.mapError(java.io.IOException("stream closed"))
        assertTrue(error is AppError.Network)
    }

    @Test
    fun `maps unknown to Unknown`() {
        val error = mapper.mapError(IllegalStateException("boom"))
        assertTrue(error is AppError.Unknown)
    }
}
