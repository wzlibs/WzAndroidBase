package com.wz.base.feature.contentlist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentListAdapterTest {
    private val contentItem = ContentListItem(id = "item_01", title = "Sample content 1", isLocked = true)
    private val unlockedContentItem = contentItem.copy(isLocked = false)

    @Test
    fun `view type of an item row is the content item type`() {
        assertEquals(ContentListAdapter.CONTENT_ITEM, ContentListAdapter.viewTypeOf(ContentListRow.Item(contentItem)))
    }

    @Test
    fun `view type of a native ad row is the native ad type`() {
        assertEquals(ContentListAdapter.NATIVE_AD_ITEM, ContentListAdapter.viewTypeOf(ContentListRow.NativeAd))
    }

    @Test
    fun `diff items are the same for content rows with the same id`() {
        assertTrue(
            ContentListAdapter.diffCallback.areItemsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.Item(unlockedContentItem),
            ),
        )
    }

    @Test
    fun `diff items differ for content rows with different ids`() {
        assertFalse(
            ContentListAdapter.diffCallback.areItemsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.Item(contentItem.copy(id = "item_02")),
            ),
        )
    }

    @Test
    fun `diff items differ across row kinds`() {
        assertFalse(
            ContentListAdapter.diffCallback.areItemsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.NativeAd,
            ),
        )
        assertFalse(
            ContentListAdapter.diffCallback.areItemsTheSame(
                ContentListRow.NativeAd,
                ContentListRow.Item(contentItem),
            ),
        )
    }

    @Test
    fun `diff native ad rows are always the same item`() {
        assertTrue(ContentListAdapter.diffCallback.areItemsTheSame(ContentListRow.NativeAd, ContentListRow.NativeAd))
    }

    @Test
    fun `diff contents are the same only for equal rows`() {
        assertTrue(
            ContentListAdapter.diffCallback.areContentsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.Item(contentItem),
            ),
        )
        assertFalse(
            ContentListAdapter.diffCallback.areContentsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.Item(unlockedContentItem),
            ),
        )
        assertFalse(
            ContentListAdapter.diffCallback.areContentsTheSame(
                ContentListRow.Item(contentItem),
                ContentListRow.NativeAd,
            ),
        )
        assertTrue(ContentListAdapter.diffCallback.areContentsTheSame(ContentListRow.NativeAd, ContentListRow.NativeAd))
    }
}
