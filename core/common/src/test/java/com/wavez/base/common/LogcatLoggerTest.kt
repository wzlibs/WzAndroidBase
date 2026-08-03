package com.wavez.base.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class RecordingLogcatLogger(debugEnabled: Boolean) : LogcatLogger(debugEnabled) {
    val records = mutableListOf<String>()

    override fun writeLog(level: Level, tag: String, message: String, throwable: Throwable?) {
        records += "$level:$tag:$message"
    }
}

class LogcatLoggerTest {

    @Test
    fun `logs when debug enabled`() {
        val logger = RecordingLogcatLogger(debugEnabled = true)

        logger.d("Tag", "hello")

        assertEquals(listOf("DEBUG:Tag:hello"), logger.records)
    }

    @Test
    fun `does not log when debug disabled`() {
        val logger = RecordingLogcatLogger(debugEnabled = false)

        logger.d("Tag", "hello")

        assertTrue(logger.records.isEmpty())
    }

    @Test
    fun `error includes ERROR level`() {
        val logger = RecordingLogcatLogger(debugEnabled = true)

        logger.e("Tag", "boom", null)

        assertEquals(listOf("ERROR:Tag:boom"), logger.records)
    }
}
