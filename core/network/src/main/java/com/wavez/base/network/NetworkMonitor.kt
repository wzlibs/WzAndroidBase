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
        // Register exactly once for the whole process lifetime: the callback stays active while the
        // app is backgrounded so isConnected keeps reflecting the real network state. Never unregister
        // in onStop — re-registering on every foreground transition would leak duplicate callbacks.
        connectivityManager.registerDefaultNetworkCallback(callback)
    }

    override fun onStart(owner: LifecycleOwner) {
        seedInitialState()
    }

    // Intentionally no onStop: the callback stays registered while the app is backgrounded so
    // isConnected keeps reflecting the real network state. reset()-on-stop made the app report
    // "offline" for the whole background period and could flash a false transition on resume.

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
