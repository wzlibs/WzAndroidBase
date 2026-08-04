package com.wz.base.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import com.wz.base.common.UiEvent

/**
 * Base Activity for screens using ViewBinding. Handles one-shot [UiEvent]s via [onUiEvent].
 * Subclasses must be annotated with `@AndroidEntryPoint`.
 */
abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreate or after onDestroy" }

    protected abstract fun onCreateBinding(inflater: LayoutInflater): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = onCreateBinding(layoutInflater)
        setContentView(binding.root)
        setupBackPress()
        onViewCreated(savedInstanceState)
    }

    /**
     * Called after binding is inflated and set. Subclasses bind ViewModels, observers and listeners here.
     */
    protected open fun onViewCreated(savedInstanceState: Bundle?) = Unit

    /**
     * Override to handle one-shot events. Default implementation shows a snackbar for messages.
     */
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
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            },
        )
    }

    /**
     * Whether the default back handling is allowed. Override to intercept (e.g. during loading).
     */
    protected open fun canBack(): Boolean = true

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}

/**
 * Base Fragment for screens using ViewBinding.
 */
abstract class BaseFragment<VB : ViewBinding> : androidx.fragment.app.Fragment() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreateView or after onDestroyView" }

    protected abstract fun onCreateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): VB

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = onCreateBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        onFragmentViewCreated(savedInstanceState)
    }

    protected open fun onFragmentViewCreated(savedInstanceState: Bundle?) = Unit

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
