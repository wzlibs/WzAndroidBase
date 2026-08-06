package com.wz.base.core.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewbinding.ViewBinding

abstract class BaseFragment<VB : ViewBinding> : androidx.fragment.app.Fragment() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreateView or after onDestroyView" }

    protected var savedState: Bundle? = null
        private set

    protected abstract fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        savedState = savedInstanceState
        initConfig(savedInstanceState)
        _binding = onCreateBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        initListener()
        initObserver()
    }

    protected open fun initConfig(savedInstanceState: Bundle?) = Unit

    protected open fun initListener() = Unit

    protected open fun initObserver() = Unit

    protected open fun release() = Unit

    override fun onDestroyView() {
        release()
        super.onDestroyView()
        _binding = null
    }
}
