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
 * Base Activity for screens using ViewBinding.
 *
 * Lifecycle hooks (all `open fun`, called in order):
 * [initConfig] → [onCreateBinding] → [initView] → [initListener] → [initObserver],
 * and [release] on destroy.
 *
 * Handles one-shot [UiEvent]s via [onUiEvent]. Subclasses must be annotated with
 * `@AndroidEntryPoint`.
 */
abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreate or after onDestroy" }

    /**
     * The saved instance state from [onCreate]. Null on a fresh launch.
     */
    protected var savedState: Bundle? = null
        private set

    protected abstract fun onCreateBinding(inflater: LayoutInflater): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        savedState = savedInstanceState
        initConfig()
        _binding = onCreateBinding(layoutInflater)
        setContentView(binding.root)
        setupBackPress()
        initView()
        initListener()
        initObserver()
    }

    /**
     * Called before the binding is inflated (no [binding] access here). Configure window/theme
     * options, flags, etc.
     */
    protected open fun initConfig() = Unit

    /**
     * Called after the binding is inflated and set. Initialize views/adapters here.
     */
    protected open fun initView() = Unit

    /**
     * Called after [initView]. Register listeners here.
     */
    protected open fun initListener() = Unit

    /**
     * Called after [initListener]. Observe ViewModels/flows and load data here.
     */
    protected open fun initObserver() = Unit

    /**
     * Called from [onDestroy]. Release resources, unregister observers.
     */
    protected open fun release() = Unit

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
        release()
        super.onDestroy()
        _binding = null
    }
}

/**
 * Base Fragment for screens using ViewBinding.
 *
 * Lifecycle hooks (all `open fun`, called in order from `onCreateView`/`onViewCreated`):
 * [initConfig] → [onCreateBinding] → [initView] → [initListener] → [initObserver],
 * and [release] on view destruction.
 */
abstract class BaseFragment<VB : ViewBinding> : androidx.fragment.app.Fragment() {
    private var _binding: VB? = null
    protected val binding: VB
        get() = checkNotNull(_binding) { "binding accessed before onCreateView or after onDestroyView" }

    /**
     * The saved instance state from [onCreateView]. Null on a fresh creation.
     */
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
        initConfig()
        _binding = onCreateBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?,
    ) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initListener()
        initObserver()
    }

    /**
     * Called before the binding is inflated (no [binding] access here).
     */
    protected open fun initConfig() = Unit

    /**
     * Called after the binding is inflated and the view hierarchy created. Initialize views here.
     */
    protected open fun initView() = Unit

    /**
     * Called after [initView]. Register listeners here.
     */
    protected open fun initListener() = Unit

    /**
     * Called after [initListener]. Observe ViewModels/flows and load data here.
     */
    protected open fun initObserver() = Unit

    /**
     * Called from [onDestroyView]. Release resources, unregister observers.
     */
    protected open fun release() = Unit

    override fun onDestroyView() {
        release()
        super.onDestroyView()
        _binding = null
    }
}
