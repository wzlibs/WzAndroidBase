package com.wz.base.feature.contentlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.wz.base.databinding.ItemContentBinding

class ContentListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var rows: List<ContentListRow> = emptyList()

    fun submitList(rows: List<ContentListRow>) {
        this.rows = rows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int = CONTENT_ITEM

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): RecyclerView.ViewHolder =
        ItemViewHolder(
            ItemContentBinding.inflate(LayoutInflater.from(parent.context), parent, false),
        )

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
    ) {
        val row = rows[position]
        require(row is ContentListRow.Item) { "Unsupported content row: $row" }
        (holder as ItemViewHolder).bind(row.content)
    }

    private class ItemViewHolder(
        private val binding: ItemContentBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ContentListItem) {
            binding.tvTitle.text = item.title
        }
    }

    private companion object {
        const val CONTENT_ITEM = 0
    }
}
