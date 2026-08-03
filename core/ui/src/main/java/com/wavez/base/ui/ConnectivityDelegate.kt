package com.wavez.base.ui

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.wavez.base.common.ConnectivityMonitor
import kotlinx.coroutines.launch

class ConnectivityDelegate(
    lifecycleOwner: LifecycleOwner,
    monitor: ConnectivityMonitor,
    onLost: () -> Unit = {},
    onRestored: () -> Unit = {},
) {
    init {
        lifecycleOwner.lifecycleScope.launch {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                var previous: Boolean? = null
                monitor.isConnected.collect { connected ->
                    when {
                        previous == true && !connected -> onLost()
                        previous == false && connected -> onRestored()
                    }
                    previous = connected
                }
            }
        }
    }
}
