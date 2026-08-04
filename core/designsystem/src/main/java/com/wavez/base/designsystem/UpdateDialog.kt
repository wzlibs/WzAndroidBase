package com.wavez.base.designsystem

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/**
 * Force-update dialog. When [isMandatory] is `true` there is no dismiss path — the user must
 * update to continue. `:core:designsystem` deliberately does not depend on `:core:update`; callers
 * map their `UpdateInfo` into these plain params.
 */
@Composable
fun UpdateDialog(
    title: String,
    message: String,
    isMandatory: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isMandatory) onDismiss() },
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onUpdate) { Text("Update now") }
        },
        dismissButton = {
            if (!isMandatory) {
                TextButton(onClick = onDismiss) { Text("Later") }
            }
        },
    )
}
