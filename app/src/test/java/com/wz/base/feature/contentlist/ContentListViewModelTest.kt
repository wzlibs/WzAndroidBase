package com.wz.base.feature.contentlist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContentListViewModelTest {
    @Test
    fun `exposes a scrollable sample list with stable ids and titles`() =
        runTest {
            val rows = ContentListViewModel().rows.value
            val items = rows.filterIsInstance<ContentListRow.Item>().map { it.content }

            assertTrue(items.size >= 10)
            assertEquals(items.size, items.map(ContentListItem::id).toSet().size)
            assertTrue(items.all { it.id.isNotBlank() && it.title.isNotBlank() })
        }

    @Test
    fun `inserts native ad rows at a regular interval without removing content items`() =
        runTest {
            val rows = ContentListViewModel().rows.value
            val items = rows.filterIsInstance<ContentListRow.Item>().map { it.content }
            val adPositions =
                rows.mapIndexedNotNull { index, row ->
                    index.takeIf { row == ContentListRow.NativeAd }
                }

            assertEquals(12, items.size)
            assertEquals(items.size, items.map(ContentListItem::id).toSet().size)
            assertTrue(adPositions.isNotEmpty())
            assertTrue(adPositions.first() > 0)
            assertEquals(1, adPositions.zipWithNext { first, second -> second - first }.toSet().size)
            assertTrue(adPositions.zipWithNext { first, second -> second - first }.all { it > 1 })
        }
}
