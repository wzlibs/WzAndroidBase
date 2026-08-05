package com.wz.base.ui

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.wz.base.common.UiEvent

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreate or after onDestroy" }

    protected var savedState: Bundle? = null
        private set

    protected abstract fun onCreateBinding(inflater: LayoutInflater): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedState = savedInstanceState
        initConfig(savedInstanceState)
        _binding = onCreateBinding(layoutInflater)
        setContentView(binding.root)
        setupBackPress()
        initListener()
        initObserver()
    }

    protected open fun initConfig(savedInstanceState: Bundle?) = Unit

    protected open fun initListener() = Unit

    protected open fun initObserver() = Unit

    protected open fun release() = Unit

    protected open fun onUiEvent(event: UiEvent) {
        when (event) {
            is UiEvent.ShowMessage -> SnackbarHelper.show(this, event.message)
            is UiEvent.ShowError -> SnackbarHelper.show(this, event.message)
            UiEvent.DismissLoading -> Unit
            UiEvent.Back -> onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (canBack()) {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            },
        )
    }

    protected open fun canBack(): Boolean = true

    override fun onDestroy() {
        release()
        super.onDestroy()
        _binding = null
    }
}
