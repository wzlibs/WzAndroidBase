package com.wz.base.feature.contentlist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.viewbinding.ViewBinding
import com.wz.base.core.ui.BaseAdapter
import com.wz.base.databinding.ItemContentBinding
import com.wz.base.databinding.ItemContentNativeAdBinding

class ContentListAdapter : BaseAdapter<ContentListRow, ViewBinding>(diffCallback) {
    var onLockedItemClick: ((String) -> Unit)? = null

    override fun getItemViewType(item: ContentListRow): Int = viewTypeOf(item)

    override fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): ViewBinding = error("multi view type adapter: use the viewType overload")

    override fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: Int,
    ): ViewBinding =
        when (viewType) {
            NATIVE_AD_ITEM -> ItemContentNativeAdBinding.inflate(inflater, parent, false)
            else -> ItemContentBinding.inflate(inflater, parent, false)
        }

    override fun bind(
        viewBinding: ViewBinding,
        item: ContentListRow,
        position: Int,
    ) {
        when (item) {
            is ContentListRow.Item -> {
                val binding = viewBinding as ItemContentBinding
                binding.tvTitle.text = item.content.title
                binding.tvLocked.visibility = if (item.content.isLocked) View.VISIBLE else View.GONE
                binding.root.setOnClickListener {
                    if (item.content.isLocked) onLockedItemClick?.invoke(item.content.id)
                }
            }

            ContentListRow.NativeAd -> Unit
        }
    }

    companion object {
        internal fun viewTypeOf(item: ContentListRow): Int =
            when (item) {
                is ContentListRow.Item -> CONTENT_ITEM
                ContentListRow.NativeAd -> NATIVE_AD_ITEM
            }

        internal val diffCallback =
            object : DiffUtil.ItemCallback<ContentListRow>() {
                override fun areItemsTheSame(
                    oldItem: ContentListRow,
                    newItem: ContentListRow,
                ): Boolean =
                    when {
                        oldItem is ContentListRow.Item && newItem is ContentListRow.Item ->
                            oldItem.content.id == newItem.content.id

                        oldItem is ContentListRow.NativeAd && newItem is ContentListRow.NativeAd -> true

                        else -> false
                    }

                override fun areContentsTheSame(
                    oldItem: ContentListRow,
                    newItem: ContentListRow,
                ): Boolean = oldItem == newItem
            }

        const val CONTENT_ITEM = 0
        const val NATIVE_AD_ITEM = 1
    }
}
