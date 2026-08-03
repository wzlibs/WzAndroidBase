package com.wavez.base.datastore

data class DataStoreConfig(val fileName: String) {
    init {
        require(fileName.isNotBlank()) { "fileName must not be blank." }
    }
}
