package com.wz.base.core.data.local.database

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultCacheRepositoryTest {
    private data class Item(
        val id: Int,
        val name: String,
    )

    @Test
    fun `observe returns cached value when present`() =
        runTest {
            val cached = MutableStateFlow<Item?>(Item(1, "cached"))
            val repo =
                DefaultCacheRepository(
                    observeCached = cached,
                    fetchRemote = { Item(2, "remote") },
                    storeCache = { cached.value = it },
                )
            assertEquals(Item(1, "cached"), repo.observe().first())
        }

    @Test
    fun `observe fetches and caches when cache empty`() =
        runTest {
            val cached = MutableStateFlow<Item?>(null)
            val repo =
                DefaultCacheRepository(
                    observeCached = cached,
                    fetchRemote = { Item(2, "remote") },
                    storeCache = { cached.value = it },
                )
            assertEquals(Item(2, "remote"), repo.observe().first())
            assertEquals(Item(2, "remote"), cached.value)
        }

    @Test
    fun `getCached returns null when empty`() =
        runTest {
            val cached = MutableStateFlow<Item?>(null)
            val repo =
                DefaultCacheRepository(
                    observeCached = cached,
                    fetchRemote = { Item(1, "remote") },
                    storeCache = { cached.value = it },
                )
            assertNull(repo.getCached())
        }

    @Test
    fun `refresh fetches and stores`() =
        runTest {
            val cached = MutableStateFlow<Item?>(null)
            val repo =
                DefaultCacheRepository(
                    observeCached = cached,
                    fetchRemote = { Item(3, "fresh") },
                    storeCache = { cached.value = it },
                )
            repo.refresh()
            assertEquals(Item(3, "fresh"), cached.value)
        }
}
