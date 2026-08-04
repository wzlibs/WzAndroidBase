package com.wavez.base.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.wavez.base.common.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {
    protected lateinit var binding: VB
        private set

    private var loadingView: View? = null

    protected abstract fun inflateBinding(inflater: LayoutInflater): VB
    protected open fun initView() = Unit
    protected open fun initListener() = Unit
    protected open fun initObserver() = Unit
    protected open fun onHandleBackPressed(): Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = inflateBinding(layoutInflater)
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!onHandleBackPressed()) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
        val initialPaddingStart = ViewCompat.getPaddingStart(binding.root)
        val initialPaddingTop = binding.root.paddingTop
        val initialPaddingEnd = ViewCompat.getPaddingEnd(binding.root)
        val initialPaddingBottom = binding.root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            ViewCompat.setPaddingRelative(
                view,
                initialPaddingStart + bars.left,
                initialPaddingTop + bars.top,
                initialPaddingEnd + bars.right,
                initialPaddingBottom + bars.bottom,
            )
            insets
        }
        initView()
        initListener()
        initObserver()
    }

    protected fun collectEvents(events: Flow<UiEvent>, onEvent: (UiEvent) -> Unit) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                events.collect(onEvent)
            }
        }
    }

    fun showLoading() {
        if (loadingView != null) return
        loadingView = createLoadingView(this).also { view ->
            addContentView(view, ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT))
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

    private companion object {
        const val MATCH_PARENT = ViewGroup.LayoutParams.MATCH_PARENT
    }
}
