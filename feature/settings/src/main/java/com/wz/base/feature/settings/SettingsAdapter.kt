package com.wz.base.feature.settings

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.wz.base.feature.settings.databinding.ItemSettingsRowBinding
import com.wz.base.ui.BaseAdapter

/**
 * Settings rows: title + optional value, with a click listener per row.
 */
class SettingsAdapter(
    private val onRowClick: (SettingRow) -> Unit,
) : BaseAdapter<SettingRow, ItemSettingsRowBinding>(diffCallback) {
    override fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): ItemSettingsRowBinding = ItemSettingsRowBinding.inflate(inflater, parent, false)

    override fun bind(
        viewBinding: ItemSettingsRowBinding,
        item: SettingRow,
        position: Int,
    ) {
        viewBinding.tvTitle.setText(item.titleRes)
        viewBinding.tvValue.text = item.value
        viewBinding.root.setOnClickListener { onRowClick(item) }
    }

    companion object {
        private val diffCallback =
            object : DiffUtil.ItemCallback<SettingRow>() {
                override fun areItemsTheSame(
                    oldItem: SettingRow,
                    newItem: SettingRow,
                ): Boolean = oldItem.id == newItem.id

                override fun areContentsTheSame(
                    oldItem: SettingRow,
                    newItem: SettingRow,
                ): Boolean = oldItem == newItem
            }
    }
}

data class SettingRow(
    val id: String,
    val titleRes: Int,
    val value: String? = null,
) {
    val isClickable: Boolean
        get() = value != null
}
