package com.wz.base.core.network

import com.wz.base.core.common.ApiResult
import com.wz.base.core.common.AppError
import com.wz.base.core.common.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SafeApiCallerTest {
    private class NoOpLogger : Logger {
        override fun v(
            tag: String,
            message: String,
        ) = Unit

        override fun d(
            tag: String,
            message: String,
        ) = Unit

        override fun i(
            tag: String,
            message: String,
        ) = Unit

        override fun w(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit

        override fun e(
            tag: String,
            message: String,
            throwable: Throwable?,
        ) = Unit
    }

    private val caller =
        SafeApiCaller(
            ErrorMapper(kotlinx.serialization.json.Json { ignoreUnknownKeys = true }),
            NoOpLogger(),
        )

    @Test
    fun `returns success with data`() =
        runTest {
            val result = caller.safeApiCall { "data" }
            assertEquals(ApiResult.Success("data"), result)
        }

    @Test
    fun `returns mapped error on exception`() =
        runTest {
            val result = caller.safeApiCall<Unit> { throw java.net.UnknownHostException("x") }
            assertTrue(result is ApiResult.Error)
            assertTrue((result as ApiResult.Error).error is AppError.Network)
        }

    @Test
    fun `rethrows cancellation`() =
        runTest {
            var thrown: CancellationException? = null
            try {
                caller.safeApiCall<Unit> { throw CancellationException("cancelled") }
            } catch (e: CancellationException) {
                thrown = e
            }
            assertEquals("cancelled", thrown?.message)
        }
}
