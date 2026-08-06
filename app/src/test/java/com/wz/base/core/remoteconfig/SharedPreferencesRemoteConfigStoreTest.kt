package com.wz.base.core.remoteconfig

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class SharedPreferencesRemoteConfigStoreTest {
    private fun createStore(): SharedPreferencesRemoteConfigStore = SharedPreferencesRemoteConfigStore(RuntimeEnvironment.getApplication())

    @Test
    fun `returns defaults for missing keys`() {
        val store = createStore()

        assertEquals("fallback", store.getString("missing", "fallback"))
        assertEquals(42L, store.getLong("missing", 42L))
        assertTrue(store.getBoolean("missing", true))
    }

    @Test
    fun `saveAll persists values and makes them readable`() {
        val store = createStore()

        store.saveAll(
            mapOf(
                "k_long" to "1500",
                "k_bool" to "true",
                "k_str" to "abc",
            ),
        )

        assertEquals(1500L, store.getLong("k_long", 0L))
        assertTrue(store.getBoolean("k_bool", false))
        assertEquals("abc", store.getString("k_str", ""))
    }

    @Test
    fun `values survive a new store instance on the same preferences`() {
        createStore().saveAll(mapOf("k_long" to "2500"))

        val reloaded = createStore()

        assertEquals(2500L, reloaded.getLong("k_long", 0L))
    }

    @Test
    fun `observeString emits saved values`() =
        runTest {
            val store = createStore()

            store.saveAll(mapOf("k" to "v"))

            assertEquals("v", store.observeString("k").first())
        }

    @Test
    fun `getBoolean parses only strict booleans`() {
        val store = createStore()
        store.saveAll(mapOf("k_bad" to "not-a-bool"))

        assertFalse(store.getBoolean("k_bad", false))
    }
}
