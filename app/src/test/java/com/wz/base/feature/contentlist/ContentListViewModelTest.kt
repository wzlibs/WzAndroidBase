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
            val items = rows.map { (it as ContentListRow.Item).content }

            assertTrue(items.size >= 10)
            assertEquals(items.size, items.map(ContentListItem::id).toSet().size)
            assertTrue(items.all { it.id.isNotBlank() && it.title.isNotBlank() })
        }
}
