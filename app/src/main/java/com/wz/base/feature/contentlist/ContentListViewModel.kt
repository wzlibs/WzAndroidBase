package com.wz.base.feature.contentlist

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class ContentListViewModel
    @Inject
    constructor() : ViewModel() {
        private val _rows = MutableStateFlow(buildRows())
        val rows: StateFlow<List<ContentListRow>> = _rows.asStateFlow()

        companion object {
            private const val NATIVE_AD_INTERVAL = 5

            private val sampleItems =
                (1..12).map { index ->
                    ContentListItem(
                        id = "item_${index.toString().padStart(2, '0')}",
                        title = "Sample content $index",
                    )
                }

            private fun buildRows(): List<ContentListRow> =
                sampleItems.flatMapIndexed { index, item ->
                    val rows = mutableListOf<ContentListRow>(ContentListRow.Item(item))
                    if ((index + 1) % NATIVE_AD_INTERVAL == 0) {
                        rows += ContentListRow.NativeAd
                    }
                    rows
                }
        }
    }
