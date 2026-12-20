package com.voidios.launcher.core

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: Drawable,
    val category: String = "Other",
    val isSystem: Boolean = false
)
