package com.wavez.base.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class PreferencesStoreTest {

    @Test
    fun `observe emits the default before a value is stored`() = runTest {
        val store = createStore(backgroundScope)

        assertEquals("default", store.observe(nameKey, "default").first())
    }

    @Test
    fun `set emits the updated typed value`() = runTest {
        val store = createStore(backgroundScope)

        store.observe(nameKey, "default").test {
            assertEquals("default", awaitItem())

            store.set(nameKey, "Wavez")

            assertEquals("Wavez", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `remove restores the supplied default value`() = runTest {
        val store = createStore(backgroundScope)
        store.set(nameKey, "Wavez")

        store.observe(nameKey, "default").test {
            assertEquals("Wavez", awaitItem())

            store.remove(nameKey)

            assertEquals("default", awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createStore(scope: CoroutineScope): PreferencesStore = PreferencesStore(
        PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File.createTempFile("preferences", ".preferences_pb") },
        ),
    )

    private companion object {
        val nameKey = stringPreferencesKey("name")
    }
}
