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
 * @param VB item binding type (use [ViewBinding] as the common supertype when an adapter
 *     renders multiple view types with different bindings)
 * @param diffCallback equality logic for [DiffUtil]
 */
abstract class BaseAdapter<T, VB : ViewBinding>(
    diffCallback: DiffUtil.ItemCallback<T>,
) : ListAdapter<T, BaseAdapter<T, VB>.ViewHolder>(diffCallback) {
    /**
     * View type of [item]. Defaults to a single view type; multi-type adapters override
     * this and the [createBinding]/[bind] variants that receive a `viewType`.
     */
    protected open fun getItemViewType(item: T): Int = 0

    protected abstract fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
    ): VB

    /**
     * Binding factory for the given [viewType]. Defaults to the single-type
     * [createBinding]; multi-type adapters override this and cast the result (or declare
     * `VB` as the common [ViewBinding] supertype).
     */
    protected open fun createBinding(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: Int,
    ): VB = createBinding(inflater, parent)

    protected abstract fun bind(
        viewBinding: VB,
        item: T,
        position: Int,
    )

    /**
     * Binds [item] of the given [viewType]. Defaults to the single-type [bind]; multi-type
     * adapters override this to route by view type.
     */
    protected open fun bind(
        viewBinding: VB,
        item: T,
        position: Int,
        viewType: Int,
    ) {
        bind(viewBinding, item, position)
    }

    override fun getItemViewType(position: Int): Int = getItemViewType(getItem(position))

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int,
    ): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(createBinding(inflater, parent, viewType))
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int,
    ) {
        holder.bind(getItem(position), position, getItemViewType(position))
    }

    inner class ViewHolder(
        val viewBinding: VB,
    ) : RecyclerView.ViewHolder(viewBinding.root) {
        fun bind(
            item: T,
            position: Int,
            viewType: Int,
        ) {
            this@BaseAdapter.bind(viewBinding, item, position, viewType)
        }
    }
}
