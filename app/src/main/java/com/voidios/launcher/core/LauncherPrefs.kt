package com.voidios.launcher.core

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore("voidios_prefs")

enum class SwipeAction(val title: String) {
    NOTHING("Nothing"),
    SEARCH("Search"),
    SYSTEM_NOTIF("System Notification Bar"),
    SYSTEM_CC("System Control Center"),
    BUILTIN_CC("Built-in Control Center"),
    BUILTIN_LOCK("Built-in Lockscreen")
}

data class LauncherConfig(
    val columns: Int = 4,
    val rows: Int = 4,
    val iconScale: Float = 1.0f,
    val iconCorner: Float = 0.48f,
    val iconStyleDark: Boolean = false,
    val dockBackdrop: Boolean = true,
    val dockCornerRadius: Float = 0.49f,
    val dockVerticalOffsetDp: Float = -15f,
    val searchOffsetPx: Float = 0f,
    val hideSearchCapsule: Boolean = false,
    val leftSwipeAction: SwipeAction = SwipeAction.BUILTIN_LOCK,
    val rightSwipeAction: SwipeAction = SwipeAction.BUILTIN_CC,
    val highlightsEnabled: Boolean = true,
    val useGyroscope: Boolean = false,
    val lightAngleDeg: Float = 90f,
    val highlightWidthDp: Float = 0.60f,
    val highlightColorIndex: Int = 0,
    val appAnimEnabled: Boolean = true,
    val advancedTexture: Boolean = true,
    val zoomOutPercent: Float = 14f,
    val useNewAnim: Boolean = true,
    val openDurationMs: Int = 320,
    val closeDurationMs: Int = 260,
    val widthResponse: Int = 181,
    val heightResponse: Int = 181,
    val cornerResponse: Int = 150,
    val rotationResponse: Int = 140,
    val damping: Float = 1.0f,
    val lockscreenDurationMs: Int = 340,
    val lockscreenScale: Float = 1.0f,
    val dockDurationMs: Int = 220,
    val pageSwipeDurationMs: Int = 280,
    val wallpaperUri: String = "",
    val wallpaperParallax: Boolean = true,
    val wallpaperBlurPx: Float = 0f,
    val wallpaperDarken: Float = 0f
)

class LauncherPrefs(private val ctx: Context) {
    val config: Flow<LauncherConfig> = ctx.ds.data.map { p ->
        LauncherConfig(
            columns = p[K.COLUMNS] ?: 4,
            rows = p[K.ROWS] ?: 4,
            iconScale = p[K.ICON_SCALE] ?: 1.0f,
            iconCorner = p[K.ICON_CORNER] ?: 0.48f,
            iconStyleDark = p[K.ICON_DARK] ?: false,
            dockBackdrop = p[K.DOCK_BG] ?: true,
            dockCornerRadius = p[K.DOCK_RADIUS] ?: 0.49f,
            dockVerticalOffsetDp = p[K.DOCK_Y] ?: -15f,
            searchOffsetPx = p[K.SEARCH_Y] ?: 0f,
            hideSearchCapsule = p[K.HIDE_SEARCH] ?: false,
            leftSwipeAction = SwipeAction.entries.getOrElse(p[K.LEFT_SWIPE] ?: 5) { SwipeAction.BUILTIN_LOCK },
            rightSwipeAction = SwipeAction.entries.getOrElse(p[K.RIGHT_SWIPE] ?: 4) { SwipeAction.BUILTIN_CC },
            highlightsEnabled = p[K.HL_ENABLED] ?: true,
            useGyroscope = p[K.HL_GYRO] ?: false,
            lightAngleDeg = p[K.HL_ANGLE] ?: 90f,
            highlightWidthDp = p[K.HL_WIDTH] ?: 0.60f,
            highlightColorIndex = p[K.HL_COLOR] ?: 0,
            appAnimEnabled = p[K.APP_ANIM] ?: true,
            advancedTexture = p[K.ADV_TEXTURE] ?: true,
            zoomOutPercent = p[K.ZOOM_OUT] ?: 14f,
            useNewAnim = p[K.USE_NEW_ANIM] ?: true,
            openDurationMs = p[K.OPEN_MS] ?: 320,
            closeDurationMs = p[K.CLOSE_MS] ?: 260,
            widthResponse = p[K.W_RESP] ?: 181,
            heightResponse = p[K.H_RESP] ?: 181,
            cornerResponse = p[K.C_RESP] ?: 150,
            rotationResponse = p[K.R_RESP] ?: 140,
            damping = p[K.DAMPING] ?: 1.0f,
            lockscreenDurationMs = p[K.LOCK_MS] ?: 340,
            lockscreenScale = p[K.LOCK_SCALE] ?: 1.0f,
            dockDurationMs = p[K.DOCK_MS] ?: 220,
            pageSwipeDurationMs = p[K.PAGE_MS] ?: 280,
            wallpaperUri = p[K.WALLPAPER] ?: "",
            wallpaperParallax = p[K.WP_PARALLAX] ?: true,
            wallpaperBlurPx = p[K.WP_BLUR] ?: 0f,
            wallpaperDarken = p[K.WP_DARKEN] ?: 0f
        )
    }

    suspend fun update(block: suspend (MutablePreferences) -> Unit) = ctx.ds.edit(block)

    object K {
        val COLUMNS = intPreferencesKey("columns")
        val ROWS = intPreferencesKey("rows")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val ICON_CORNER = floatPreferencesKey("icon_corner")
        val ICON_DARK = booleanPreferencesKey("icon_dark")
        val DOCK_BG = booleanPreferencesKey("dock_bg")
        val DOCK_RADIUS = floatPreferencesKey("dock_radius")
        val DOCK_Y = floatPreferencesKey("dock_y")
        val SEARCH_Y = floatPreferencesKey("search_y")
        val HIDE_SEARCH = booleanPreferencesKey("hide_search")
        val LEFT_SWIPE = intPreferencesKey("left_swipe")
        val RIGHT_SWIPE = intPreferencesKey("right_swipe")
        val HL_ENABLED = booleanPreferencesKey("hl_enabled")
        val HL_GYRO = booleanPreferencesKey("hl_gyro")
        val HL_ANGLE = floatPreferencesKey("hl_angle")
        val HL_WIDTH = floatPreferencesKey("hl_width")
        val HL_COLOR = intPreferencesKey("hl_color")
        val APP_ANIM = booleanPreferencesKey("app_anim")
        val ADV_TEXTURE = booleanPreferencesKey("adv_texture")
        val ZOOM_OUT = floatPreferencesKey("zoom_out")
        val USE_NEW_ANIM = booleanPreferencesKey("use_new_anim")
        val OPEN_MS = intPreferencesKey("open_ms")
        val CLOSE_MS = intPreferencesKey("close_ms")
        val W_RESP = intPreferencesKey("w_resp")
        val H_RESP = intPreferencesKey("h_resp")
        val C_RESP = intPreferencesKey("c_resp")
        val R_RESP = intPreferencesKey("r_resp")
        val DAMPING = floatPreferencesKey("damping")
        val LOCK_MS = intPreferencesKey("lock_ms")
        val LOCK_SCALE = floatPreferencesKey("lock_scale")
        val DOCK_MS = intPreferencesKey("dock_ms")
        val PAGE_MS = intPreferencesKey("page_ms")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val WP_PARALLAX = booleanPreferencesKey("wp_parallax")
        val WP_BLUR = floatPreferencesKey("wp_blur")
        val WP_DARKEN = floatPreferencesKey("wp_darken")
    }
}
