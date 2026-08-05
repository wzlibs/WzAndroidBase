package com.wz.base.ui

import android.app.Dialog
import android.content.Context
import android.view.ViewGroup
import android.view.Window
import android.widget.ProgressBar
import com.wz.base.designsystem.R

/**
 * Simple indeterminate progress dialog. Reused across the app for blocking operations.
 */
class LoadingDialog private constructor(
    context: Context,
) : Dialog(context, R.style.Theme_WzBase_Dialog) {
    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setCancelable(false)
        setContentView(createContentView())
    }

    private fun createContentView(): ProgressBar {
        val params =
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        return ProgressBar(context).apply {
            layoutParams = params
        }
    }

    companion object {
        fun show(context: Context): LoadingDialog {
            val dialog = LoadingDialog(context)
            dialog.show()
            return dialog
        }
    }
}
