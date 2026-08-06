package com.wz.base.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PreferencesStoreTest {
    private fun createStore(): DataStore<Preferences> {
        val file = File.createTempFile("prefs", ".preferences_pb")
        file.deleteOnExit()
        return PreferenceDataStoreFactory.create(
            produceFile = { file },
        )
    }

    @Test
    fun `returns default when key absent`() =
        runTest {
            val store = PreferencesStore(createStore(), stringPreferencesKey("missing"), "default")
            assertEquals("default", store.value.first())
        }

    @Test
    fun `returns set value`() =
        runTest {
            val dataStore = createStore()
            val key = stringPreferencesKey("k")
            val store = PreferencesStore(dataStore, key, "default")
            store.set("value")
            assertEquals("value", store.value.first())
        }

    @Test
    fun `overwrites previous value`() =
        runTest {
            val dataStore = createStore()
            val key = stringPreferencesKey("k")
            val store = PreferencesStore(dataStore, key, "default")
            store.set("first")
            store.set("second")
            assertEquals("second", store.value.first())
        }

    @Test
    fun `set persists across store instances`() =
        runTest {
            val dataStore = createStore()
            val key = stringPreferencesKey("k")
            PreferencesStore(dataStore, key, "default").set("persisted")

            val reloaded = PreferencesStore(dataStore, key, "default")
            assertEquals("persisted", reloaded.value.first())
        }
}
