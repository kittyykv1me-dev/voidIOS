package com.voidios.launcher.core

import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

object VoidSpringSpecs {
    fun width(cfg: LauncherConfig, closing: Boolean = false): SpringSpec<Float> {
        val baseMs = if (closing) cfg.closeDurationMs else cfg.openDurationMs
        val stiffness = (cfg.widthResponse.coerceIn(50, 300) * 4.2f) * (320f / baseMs.coerceAtLeast(80))
        return spring(dampingRatio = cfg.damping.coerceIn(0.5f, 1.2f), stiffness = stiffness)
    }

    fun height(cfg: LauncherConfig, closing: Boolean = false): SpringSpec<Float> {
        val baseMs = if (closing) cfg.closeDurationMs else cfg.openDurationMs
        val stiffness = (cfg.heightResponse.coerceIn(50, 300) * 4.2f) * (320f / baseMs.coerceAtLeast(80))
        return spring(dampingRatio = cfg.damping.coerceIn(0.5f, 1.2f), stiffness = stiffness)
    }

    fun corner(cfg: LauncherConfig, closing: Boolean = false): SpringSpec<Float> {
        val baseMs = if (closing) cfg.closeDurationMs else cfg.openDurationMs
        val stiffness = (cfg.cornerResponse.coerceIn(50, 300) * 3.8f) * (320f / baseMs.coerceAtLeast(80))
        return spring(dampingRatio = cfg.damping.coerceIn(0.5f, 1.2f), stiffness = stiffness)
    }

    fun rotation(cfg: LauncherConfig, closing: Boolean = false): SpringSpec<Float> {
        val baseMs = if (closing) cfg.closeDurationMs else cfg.openDurationMs
        val stiffness = (cfg.rotationResponse.coerceIn(50, 300) * 3.5f) * (320f / baseMs.coerceAtLeast(80))
        return spring(dampingRatio = cfg.damping.coerceIn(0.5f, 1.2f), stiffness = stiffness)
    }

    fun iconPress(ms: Int = 180) = spring<Float>(
        dampingRatio = 0.65f,
        stiffness = 2200f * (180f / ms.coerceAtLeast(60))
    )

    fun dockBounce(ms: Int) = spring<Float>(
        dampingRatio = 0.55f,
        stiffness = 2000f * (220f / ms.coerceAtLeast(60))
    )

    fun lockscreen(ms: Int, scale: Float) = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = (1200f / scale.coerceAtLeast(0.2f)) * (340f / ms.coerceAtLeast(80))
    )

    fun pageSnap(ms: Int) = spring<Float>(
        dampingRatio = 0.9f,
        stiffness = 1400f * (280f / ms.coerceAtLeast(80))
    )
}
