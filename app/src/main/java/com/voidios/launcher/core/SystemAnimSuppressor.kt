package com.voidios.launcher.core

import android.app.Activity
import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.os.Bundle

object SystemAnimSuppressor {
    fun launchWithoutSystemAnim(ctx: Context, intent: Intent) {
        try {
            val opts: Bundle = ActivityOptions.makeCustomAnimation(ctx, 0, 0).toBundle()
            ctx.startActivity(intent, opts)
        } catch (_: Throwable) {
            ctx.startActivity(intent)
        }
    }

    fun suppressActivityTransition(activity: Activity) {
        @Suppress("DEPRECATION")
        activity.overridePendingTransition(0, 0)
    }
}
