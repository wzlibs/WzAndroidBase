package com.wz.base.core.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding

/**
 * [ListAdapter] with [DiffUtil] ready, using ViewBinding item binding.
 *
 * @param T item type
 * @param VB item binding type
 * @param diffCallback equality logic for [DiffUtil]
 */
abstract class BaseAdapter<T, VB : ViewBinding>(
    diffCallback: DiffUtil.ItemCallback<T>,
) : ListAdapter<T, BaseAdapter<T, VB>.ViewHolder>(diffCallback) {
    protected abstract fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): VB

    protected abstract fun bind(
        viewBinding: VB,
        item: T,
        position: Int,
    )

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(createBinding(inflater, parent))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position), position)
    }

    inner class ViewHolder(
        val viewBinding: VB,
    ) : RecyclerView.ViewHolder(viewBinding.root) {
        fun bind(
            item: T,
            position: Int,
        ) {
            this@BaseAdapter.bind(viewBinding, item, position)
        }
    }
}
