package com.wz.base.feature.language

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.wz.base.databinding.ItemLanguageBinding
import com.wz.base.core.ui.BaseAdapter

/**
 * Renders the [Language] list with label and single-selection highlight.
 */
class LanguageAdapter(
    private val onLanguageClick: (Language) -> Unit,
) : BaseAdapter<Language, ItemLanguageBinding>(DiffCallback) {
    private var selectedCode: String? = null

    fun setSelected(code: String) {
        selectedCode = code
        notifyItemRangeChanged(0, itemCount)
    }

    override fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): ItemLanguageBinding = ItemLanguageBinding.inflate(inflater, parent, false)

    override fun bind(
        viewBinding: ItemLanguageBinding,
        item: Language,
        position: Int,
    ) {
        viewBinding.tvLabel.text = item.label
        viewBinding.root.isSelected = item.code == selectedCode
        viewBinding.root.setOnClickListener { onLanguageClick(item) }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Language>() {
        override fun areItemsTheSame(
            oldItem: Language,
            newItem: Language,
        ): Boolean = oldItem.code == newItem.code

        override fun areContentsTheSame(
            oldItem: Language,
            newItem: Language,
        ): Boolean = oldItem == newItem
    }
}
