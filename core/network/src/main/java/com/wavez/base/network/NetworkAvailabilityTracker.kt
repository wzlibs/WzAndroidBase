package com.wavez.base.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NetworkAvailabilityTracker {

    // Mutated from the ConnectivityManager callback thread (onNetworkAvailable/onNetworkLost)
    // and also from the main thread (seedInitialState in NetworkMonitor.onStart). A plain
    // mutableSetOf() is not safe under that cross-thread access; guard every read-modify-write
    // with this lock so the set mutation and the isConnected update it drives stay atomic together.
    private val lock = Any()
    private val activeNetworks = mutableSetOf<Any>()
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun onNetworkAvailable(network: Any) {
        synchronized(lock) {
            activeNetworks += network
            _isConnected.value = activeNetworks.isNotEmpty()
        }
    }

    fun onNetworkLost(network: Any) {
        synchronized(lock) {
            activeNetworks -= network
            _isConnected.value = activeNetworks.isNotEmpty()
        }
    }
}
