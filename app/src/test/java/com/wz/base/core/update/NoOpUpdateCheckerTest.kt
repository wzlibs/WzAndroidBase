package com.wz.base.core.update

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NoOpUpdateCheckerTest {
    private val checker = NoOpUpdateChecker()

    @Test
    fun `always reports up to date`() =
        runTest {
            assertEquals(UpdateStatus.UpToDate, checker.check())
        }
}
