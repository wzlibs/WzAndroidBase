package com.wz.base.core.ui

import android.content.Context
import android.view.View
import com.google.android.material.snackbar.Snackbar

/**
 * Helper for showing snackbars on Activities/Fragments.
 */
object SnackbarHelper {
    fun show(
        context: Context,
        message: String,
        anchorView: View? = null,
    ) {
        val activity = context.findActivity() ?: return
        val view = anchorView ?: activity.window.decorView.findViewById<View>(android.R.id.content)
        Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show()
    }

    fun showLong(
        context: Context,
        message: String,
    ) {
        val activity = context.findActivity() ?: return
        val view = activity.window.decorView.findViewById<View>(android.R.id.content)
        Snackbar.make(view, message, Snackbar.LENGTH_LONG).show()
    }

    private tailrec fun Context.findActivity(): android.app.Activity? =
        when (this) {
            is android.app.Activity -> this
            is android.content.ContextWrapper -> baseContext.findActivity()
            else -> null
        }
}
