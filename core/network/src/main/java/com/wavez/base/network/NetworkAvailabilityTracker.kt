package com.wavez.base.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class NetworkAvailabilityTracker {

    private val activeNetworks = mutableSetOf<Any>()
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    fun onNetworkAvailable(network: Any) {
        activeNetworks += network
        _isConnected.value = activeNetworks.isNotEmpty()
    }

    fun onNetworkLost(network: Any) {
        activeNetworks -= network
        _isConnected.value = activeNetworks.isNotEmpty()
    }

    /** Clears all tracked networks and resets [isConnected] to `false`. */
    fun reset() {
        activeNetworks.clear()
        _isConnected.value = false
    }
}
