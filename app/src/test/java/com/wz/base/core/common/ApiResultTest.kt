package com.wz.base.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiResultTest {
    @Test
    fun `success holds data and isSuccess true`() {
        val result: ApiResult<Int> = 42.asSuccess()
        assertTrue(result.isSuccess)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `error isSuccess false and getOrNull null`() {
        val result: ApiResult<Int> = AppError.Network.asError()
        assertFalse(result.isSuccess)
        assertNull(result.getOrNull())
    }

    @Test
    fun `getOrElse returns data on success`() {
        val result: ApiResult<Int> = 7.asSuccess()
        assertEquals(7, result.getOrElse { 0 })
    }

    @Test
    fun `getOrElse returns default on error`() {
        val result: ApiResult<Int> = AppError.Network.asError()
        assertEquals(0, result.getOrElse { 0 })
    }

    @Test
    fun `map transforms success value`() {
        val result: ApiResult<Int> = 2.asSuccess()
        assertEquals(ApiResult.Success(4), result.map { it * 2 })
    }

    @Test
    fun `map passes error through unchanged`() {
        val result: ApiResult<Int> = AppError.Auth.asError()
        assertTrue(result.map { it * 2 } is ApiResult.Error)
    }
}
