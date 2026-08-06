package com.wz.base.core.data.local.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

/**
 * Generic remote-first, cache-fallback repository pattern.
 *
 * - [observe]: emits cached data first, then fresh data from [fetchRemote] and stores it.
 * - [getCached]: reads the local cache only.
 * - [refresh]: forces a remote fetch and stores the result.
 */
interface CacheRepository<T> {
    fun observe(): Flow<T?>

    suspend fun getCached(): T?

    suspend fun refresh()
}

/**
 * Default [CacheRepository] backed by a cache flow and a suspend remote fetch.
 * On collection: emits the cached value (if any), then fetches fresh data, stores it,
 * and emits it. Emitting the store is done after the emit to avoid re-entrant updates.
 *
 * @param observeCached flow of cached value (e.g. `dao.observeById(...)`)
 * @param fetchRemote suspend remote call returning the fresh value
 * @param storeCache suspend cache write
 */
class DefaultCacheRepository<T>(
    private val observeCached: Flow<T?>,
    private val fetchRemote: suspend () -> T,
    private val storeCache: suspend (T) -> Unit,
) : CacheRepository<T> {
    override fun observe(): Flow<T?> =
        flow {
            val cached = observeCached.first()
            if (cached != null) {
                emit(cached)
                return@flow
            }

            val fresh = runCatching { fetchRemote() }.getOrNull()
            if (fresh != null) {
                storeCache(fresh)
            }
            emit(fresh)
        }

    override suspend fun getCached(): T? = observeCached.first()

    override suspend fun refresh() {
        val fresh = fetchRemote()
        storeCache(fresh)
    }
}
