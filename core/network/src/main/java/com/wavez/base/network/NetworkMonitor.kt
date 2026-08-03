package com.wavez.base.network

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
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
        seedInitialState()
        connectivityManager.registerDefaultNetworkCallback(callback)
    }

    override fun onStop(owner: LifecycleOwner) {
        // Unregister first: a callback already in flight on the ConnectivityManager's internal
        // thread could otherwise land between reset() and unregister() and re-set isConnected
        // right as the app backgrounds, reopening the exact race this fix is meant to close.
        connectivityManager.unregisterNetworkCallback(callback)
        tracker.reset()
    }

    /**
     * Registering [callback] only reports future connectivity transitions, so without seeding,
     * a device that is already offline at registration time is indistinguishable from "not yet
     * known" until the next transition. Query the currently active network up front instead.
     */
    private fun seedInitialState() {
        val activeNetwork = connectivityManager.activeNetwork ?: return
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return
        val isUsable = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        if (isUsable) {
            tracker.onNetworkAvailable(activeNetwork)
        }
    }
}
