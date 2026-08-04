package com.wavez.base.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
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

    @Test
    fun `observe recovers as the default value when the underlying DataStore throws IOException`() = runTest {
        val store = PreferencesStore(ThrowingIOExceptionDataStore())

        assertEquals("default", store.observe(nameKey, "default").first())
    }

    @Test
    fun `observe rethrows non-IOException failures instead of swallowing them`() = runTest {
        val store = PreferencesStore(
            object : DataStore<Preferences> {
                override val data: Flow<Preferences> = flow { throw IllegalStateException("boom") }
                override suspend fun updateData(transform: suspend (Preferences) -> Preferences) =
                    error("not used")
            },
        )

        try {
            store.observe(nameKey, "default").first()
            error("expected IllegalStateException to propagate")
        } catch (e: IllegalStateException) {
            assertEquals("boom", e.message)
        }
    }

    @Test
    fun `set swallows IOException so a failed write never crashes the caller`() = runTest {
        val store = PreferencesStore(ThrowingWriteDataStore())

        store.set(nameKey, "Wavez")
    }

    @Test
    fun `remove swallows IOException so a failed write never crashes the caller`() = runTest {
        val store = PreferencesStore(ThrowingWriteDataStore())

        store.remove(nameKey)
    }

    /** Mimics DataStore's own behavior of surfacing a corrupt/unreadable file as an [IOException]. */
    private class ThrowingIOExceptionDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { throw IOException("corrupt preferences file") }

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences =
            error("not used in this test")
    }

    /** DataStore whose write path ([DataStore.updateData]) always fails. */
    private class ThrowingWriteDataStore : DataStore<Preferences> {
        override val data: Flow<Preferences> = flow { emit(emptyPreferences()) }

        override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
            throw IOException("disk full")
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
