package com.wz.base.core.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.viewbinding.ViewBinding
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class BaseAdapterTest {
    private class TestItemBinding(
        private val view: View,
    ) : ViewBinding {
        override fun getRoot(): View = view
    }

    private class TestAdapter : BaseAdapter<Item, TestItemBinding>(diffCallback) {
        companion object {
            private val diffCallback =
                object : DiffUtil.ItemCallback<Item>() {
                    override fun areItemsTheSame(
                        oldItem: Item,
                        newItem: Item,
                    ): Boolean = oldItem.id == newItem.id

                    override fun areContentsTheSame(
                        oldItem: Item,
                        newItem: Item,
                    ): Boolean = oldItem == newItem
                }
        }

        fun itemAt(position: Int): Item = getItem(position)

        override fun createBinding(
            inflater: LayoutInflater,
            parent: ViewGroup,
        ): TestItemBinding = TestItemBinding(View(RuntimeEnvironment.getApplication()))

        override fun bind(
            viewBinding: TestItemBinding,
            item: Item,
            position: Int,
        ) = Unit
    }

    private data class Item(
        val id: Int,
        val name: String,
    )

    @Test
    fun `submitList populates items`() {
        val adapter = TestAdapter()
        adapter.submitList(listOf(Item(1, "a"), Item(2, "b")))
        assertEquals(2, adapter.itemCount)
    }

    @Test
    fun `items are exposed in order`() {
        val adapter = TestAdapter()
        adapter.submitList(listOf(Item(1, "a"), Item(2, "b")))
        assertEquals(Item(1, "a"), adapter.itemAt(0))
        assertEquals(Item(2, "b"), adapter.itemAt(1))
    }
}
