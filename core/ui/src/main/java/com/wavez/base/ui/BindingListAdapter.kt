package com.wavez.base.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding

class BindingViewHolder<VB : ViewBinding>(val binding: VB) : RecyclerView.ViewHolder(binding.root)

abstract class BindingListAdapter<T : Any, VB : ViewBinding>(
    diffCallback: DiffUtil.ItemCallback<T>,
) : ListAdapter<T, BindingViewHolder<VB>>(diffCallback) {
    abstract fun inflateBinding(inflater: LayoutInflater, parent: ViewGroup, viewType: Int): VB
    abstract fun bind(binding: VB, item: T, position: Int)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BindingViewHolder(inflateBinding(LayoutInflater.from(parent.context), parent, viewType))

    override fun onBindViewHolder(holder: BindingViewHolder<VB>, position: Int) {
        bind(holder.binding, getItem(position), position)
    }
}
