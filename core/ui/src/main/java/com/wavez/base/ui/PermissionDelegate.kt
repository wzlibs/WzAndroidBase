package com.wavez.base.ui

import android.content.Context
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class PermissionDelegate(
    private val caller: ActivityResultCaller,
    private val context: Context,
) {
    private var onResult: ((Map<String, Boolean>) -> Unit)? = null
    private val launcher = caller.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        onResult?.invoke(it)
        onResult = null
    }

    fun request(permissions: Array<String>, onResult: (Map<String, Boolean>) -> Unit) {
        this.onResult = onResult
        launcher.launch(permissions)
    }

    fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == android.content.pm.PackageManager.PERMISSION_GRANTED
}
