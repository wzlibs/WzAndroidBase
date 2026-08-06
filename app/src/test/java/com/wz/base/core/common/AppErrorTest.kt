package com.wz.base.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppErrorTest {
    @Test
    fun `business error exposes user message`() {
        val error = AppError.Business(code = 400, message = "Invalid email")
        assertEquals("Invalid email", error.userMessage)
    }

    @Test
    fun `business error with null message returns null`() {
        val error = AppError.Business(code = 400, message = null)
        assertNull(error.userMessage)
    }

    @Test
    fun `network error has no user message`() {
        assertNull(AppError.Network.userMessage)
    }

    @Test
    fun `server error carries code`() {
        assertEquals(500, (AppError.Server(500) as AppError.Server).code)
    }
}
