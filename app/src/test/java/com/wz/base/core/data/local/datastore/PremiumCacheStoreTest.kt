package com.wz.base.core.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class PremiumCacheStoreTest {
    private fun createStore(): DataStore<Preferences> {
        val file = File.createTempFile("premium_cache", ".preferences_pb")
        file.deleteOnExit()
        return PreferenceDataStoreFactory.create(produceFile = { file })
    }

    private fun createRepo(dataStore: DataStore<Preferences>): PremiumCacheStore = DefaultPremiumCacheStore(dataStore)

    @Test
    fun `read returns null when key absent`() =
        runTest {
            val repo = createRepo(createStore())
            assertNull(repo.read())
        }

    @Test
    fun `write true then read true`() =
        runTest {
            val repo = createRepo(createStore())
            repo.write(true)
            assertEquals(true, repo.read())
        }

    @Test
    fun `write overwrites previous value`() =
        runTest {
            val repo = createRepo(createStore())
            repo.write(true)
            repo.write(false)
            assertEquals(false, repo.read())
        }

    @Test
    fun `value persists across store instances on same datastore`() =
        runTest {
            val dataStore = createStore()
            DefaultPremiumCacheStore(dataStore).write(true)

            val reloaded = DefaultPremiumCacheStore(dataStore)
            assertEquals(true, reloaded.read())
        }
}
