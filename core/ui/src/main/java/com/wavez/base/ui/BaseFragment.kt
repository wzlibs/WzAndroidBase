package com.wavez.base.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.wavez.base.common.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

abstract class BaseFragment<VB : ViewBinding> : Fragment() {
    private var _binding: VB? = null
    protected val binding: VB get() = checkNotNull(_binding) { "Binding is only valid between onCreateView and onDestroyView." }

    private var loadingView: View? = null

    protected abstract fun inflateBinding(inflater: LayoutInflater, container: ViewGroup?): VB
    protected open fun initView() = Unit
    protected open fun initListener() = Unit
    protected open fun initObserver() = Unit
    protected open fun onHandleBackPressed(): Boolean = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = inflateBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!onHandleBackPressed()) {
                    isEnabled = false
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
        val initialPaddingStart = ViewCompat.getPaddingStart(view)
        val initialPaddingTop = view.paddingTop
        val initialPaddingEnd = ViewCompat.getPaddingEnd(view)
        val initialPaddingBottom = view.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // bars.left/right are physical insets; map them onto the logical padding edges so the
            // side system bars land on the correct edge in both LTR and RTL layouts.
            val isRtl = target.layoutDirection == View.LAYOUT_DIRECTION_RTL
            val startInset = if (isRtl) bars.right else bars.left
            val endInset = if (isRtl) bars.left else bars.right
            ViewCompat.setPaddingRelative(
                target,
                initialPaddingStart + startInset,
                initialPaddingTop + bars.top,
                initialPaddingEnd + endInset,
                initialPaddingBottom + bars.bottom,
            )
            insets
        }
        initView()
        initListener()
        initObserver()
    }

    protected fun collectEvents(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                events.collect(onEvent)
            }
        }
    }

    fun showLoading() {
        if (loadingView != null) return
        loadingView = createLoadingView(requireContext()).also { view ->
            (binding.root as? ViewGroup)?.addView(view, ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        }
    }

    fun dismissLoading() {
        loadingView?.let { (it.parent as? ViewGroup)?.removeView(it) }
        loadingView = null
    }

    protected open fun createLoadingView(context: Context): View = FrameLayout(context).apply {
        isClickable = true
        setBackgroundColor(0x66000000)
    }

    override fun onDestroyView() {
        dismissLoading()
        _binding = null
        super.onDestroyView()
    }

    private companion object {
        const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
    }
}
