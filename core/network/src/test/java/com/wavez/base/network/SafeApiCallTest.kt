package com.wavez.base.network

import com.wavez.base.common.AppError
import com.wavez.base.common.UiState
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SafeApiCallTest {

    @Test
    fun `returns Success when block succeeds`() = runTest {
        assertEquals(UiState.Success("ok"), safeApiCall { "ok" })
    }

    @Test
    fun `maps IOException to AppError Network`() = runTest {
        val exception = IOException("no connection")
        val result = safeApiCall<Unit> { throw exception }

        assertTrue(result is UiState.Error)
        assertEquals(exception, ((result as UiState.Error).error as AppError.Network).cause)
    }

    @Test
    fun `maps HttpException to AppError Http with status code`() = runTest {
        val response = Response.error<Any>(404, "".toResponseBody("text/plain".toMediaType()))
        val result = safeApiCall<Unit> { throw HttpException(response) }

        assertEquals(AppError.Http(404), (result as UiState.Error).error)
    }

    @Test
    fun `maps SerializationException to AppError Unknown`() = runTest {
        val exception = SerializationException("bad json")
        val result = safeApiCall<Unit> { throw exception }

        assertEquals(AppError.Unknown(exception), (result as UiState.Error).error)
    }

    @Test
    fun `maps unknown exception to AppError Unknown`() = runTest {
        val exception = IllegalStateException("boom")
        val result = safeApiCall<Unit> { throw exception }

        assertEquals(AppError.Unknown(exception), (result as UiState.Error).error)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows CancellationException instead of catching it`() = runTest {
        safeApiCall<Unit> { throw CancellationException("cancelled") }
    }
}
