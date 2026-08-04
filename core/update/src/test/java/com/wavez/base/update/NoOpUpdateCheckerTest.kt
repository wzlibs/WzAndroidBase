package com.wavez.base.update

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoOpUpdateCheckerTest {

    @Test
    fun `checkCurrentVersion always reports no update`() = runTest {
        assertNull(NoOpUpdateChecker().checkCurrentVersion())
    }
}

class UpdateInfoTest {

    @Test
    fun `isMandatory is true below the minimum version`() {
        val info = UpdateInfo(latestVersionCode = 10, minVersionCode = 8)

        assertTrue(info.isMandatory(currentVersionCode = 7))
    }

    @Test
    fun `isMandatory is false at or above the minimum version`() {
        val info = UpdateInfo(latestVersionCode = 10, minVersionCode = 8)

        assertFalse(info.isMandatory(currentVersionCode = 8))
        assertFalse(info.isMandatory(currentVersionCode = 12))
    }

    @Test
    fun `keeps release notes`() {
        assertEquals("fixed things", UpdateInfo(10, 8, "fixed things").releaseNotes)
    }
}
