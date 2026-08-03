package com.wavez.base.network

import android.net.ConnectivityManager
import android.net.Network
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.wavez.base.common.ConnectivityMonitor
import kotlinx.coroutines.flow.StateFlow

class NetworkMonitor(private val connectivityManager: ConnectivityManager) :
    ConnectivityMonitor,
    DefaultLifecycleObserver {

    private val tracker = NetworkAvailabilityTracker()
    override val isConnected: StateFlow<Boolean> = tracker.isConnected

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            tracker.onNetworkAvailable(network)
        }

        override fun onLost(network: Network) {
            tracker.onNetworkLost(network)
        }
    }

    fun start() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        connectivityManager.registerDefaultNetworkCallback(callback)
    }

    override fun onStop(owner: LifecycleOwner) {
        connectivityManager.unregisterNetworkCallback(callback)
    }
}
