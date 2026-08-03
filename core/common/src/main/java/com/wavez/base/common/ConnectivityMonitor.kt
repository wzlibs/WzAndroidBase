package com.wavez.base.common

import kotlinx.coroutines.flow.StateFlow

interface ConnectivityMonitor {
    val isConnected: StateFlow<Boolean>
}
