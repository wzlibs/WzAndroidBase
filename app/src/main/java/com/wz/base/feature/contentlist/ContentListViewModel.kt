package com.wz.base.feature.contentlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.data.local.datastore.ContentUnlockStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContentListViewModel
    @Inject
    constructor(
        private val unlockStore: ContentUnlockStore,
        private val adServeGate: AdServeGate,
    ) : ViewModel() {
        private val unlockedIds = MutableStateFlow<Set<String>>(emptySet())

        init {
            viewModelScope.launch {
                unlockedIds.value = unlockStore.read()
            }
        }

        val rows: StateFlow<List<ContentListRow>> =
            combine(unlockedIds, adServeGate.observeAdsEnabled()) { ids, adsEnabled ->
                buildRows(ids, bypass = !adsEnabled)
            }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

        fun unlock(itemId: String) {
            viewModelScope.launch {
                unlockStore.unlock(itemId)
                unlockedIds.value += itemId
            }
        }

        private fun buildRows(
            unlockedIds: Set<String>,
            bypass: Boolean,
        ): List<ContentListRow> =
            sampleItems
                .map { item -> item.copy(isLocked = isLockedForDisplay(item, bypass, unlockedIds)) }
                .flatMapIndexed { index, item ->
                    val rows = mutableListOf<ContentListRow>(ContentListRow.Item(item))
                    if ((index + 1) % NATIVE_AD_INTERVAL == 0) {
                        rows += ContentListRow.NativeAd
                    }
                    rows
                }

        companion object {
            internal fun isLockedForDisplay(
                item: ContentListItem,
                bypass: Boolean,
                unlockedIds: Set<String>,
            ): Boolean = item.isLocked && !bypass && item.id !in unlockedIds

            private const val NATIVE_AD_INTERVAL = 5

            private val sampleItems =
                (1..12).map { index ->
                    ContentListItem(
                        id = "item_${index.toString().padStart(2, '0')}",
                        title = "Sample content $index",
                        isLocked = index % 3 == 0,
                    )
                }
        }
    }
