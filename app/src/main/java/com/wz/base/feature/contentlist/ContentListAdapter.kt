package com.wz.base.feature.contentlist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wz.base.databinding.ItemContentBinding
import com.wz.base.databinding.ItemContentNativeAdBinding

class ContentListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var rows: List<ContentListRow> = emptyList()
    var onLockedItemClick: ((String) -> Unit)? = null

    fun submitList(rows: List<ContentListRow>) {
        this.rows = rows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int =
        when (rows[position]) {
            is ContentListRow.Item -> CONTENT_ITEM
            ContentListRow.NativeAd -> NATIVE_AD_ITEM
        }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder =
        when (viewType) {
            NATIVE_AD_ITEM ->
                NativeAdViewHolder(
                    ItemContentNativeAdBinding.inflate(LayoutInflater.from(parent.context), parent, false),
                )

            else ->
                ItemViewHolder(
                    ItemContentBinding.inflate(LayoutInflater.from(parent.context), parent, false),
                )
        }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
    ) {
        when (val row = rows[position]) {
            is ContentListRow.Item -> (holder as ItemViewHolder).bind(row.content, onLockedItemClick)
            ContentListRow.NativeAd -> (holder as NativeAdViewHolder).bind()
        }
    }

    private class ItemViewHolder(
        private val binding: ItemContentBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(
            item: ContentListItem,
            onLockedItemClick: ((String) -> Unit)?,
        ) {
            binding.tvTitle.text = item.title
            binding.tvLocked.visibility = if (item.isLocked) View.VISIBLE else View.GONE
            binding.root.setOnClickListener {
                if (item.isLocked) onLockedItemClick?.invoke(item.id)
            }
        }
    }

    private class NativeAdViewHolder(
        private val binding: ItemContentNativeAdBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind() {
            binding.nativeAdView.reload()
        }
    }

    private companion object {
        const val CONTENT_ITEM = 0
        const val NATIVE_AD_ITEM = 1
    }
}
