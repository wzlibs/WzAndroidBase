package com.wz.base.core.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Collects a [Flow] while the [LifecycleOwner] is at least in the [Lifecycle.State.STARTED]
 * state. Safely cancels on STOP. Typical usage: `lifecycleOwner.collectWhenStarted(flow) { ... }`.
 */
fun <T> LifecycleOwner.collectWhenStarted(
    flow: Flow<T>,
    block: suspend (T) -> Unit,
) {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect(block)
        }
    }
}
