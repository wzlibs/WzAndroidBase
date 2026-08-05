package com.wz.base.remoteconfig

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class NoOpRemoteConfigTest {
    private val config = NoOpRemoteConfig()

    @Test
    fun `returns default for getBoolean`() =
        runTest {
            assertEquals(true, config.getBoolean("flag", true))
        }

    @Test
    fun `returns default for getString`() =
        runTest {
            assertEquals("default", config.getString("key", "default"))
        }

    @Test
    fun `returns default for getLong`() =
        runTest {
            assertEquals(42L, config.getLong("key", 42L))
        }

    @Test
    fun `observeBoolean emits default once`() =
        runTest {
            assertEquals(true, config.observeBoolean("key", true).first())
        }

    @Test
    fun `refresh is no-op`() =
        runTest {
            config.refresh()
        }
}
