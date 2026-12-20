package com.voidios.launcher.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.voidios.launcher.core.AppInfo
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.VoidSpringSpecs

@Composable
fun IosAppIcon(
    app: AppInfo,
    cfg: LauncherConfig,
    onClick: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = VoidSpringSpecs.iconPress(cfg.openDurationMs),
        label = "iconPress"
    )
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    val assetBitmap = remember(app.packageName, cfg.iconStyleDark) {
        val folder = if (cfg.iconStyleDark) "icons_dark" else "icons_light"
        val idx = kotlin.math.abs(app.packageName.hashCode()) % 450
        val prefix = if (cfg.iconStyleDark) "icon_dark_" else "icon_light_"
        val name = prefix + String.format("%03d", idx) + ".png"
        runCatching {
            context.assets.open("$folder/$name").use {
                android.graphics.BitmapFactory.decodeStream(it)
            }
        }.getOrNull()
    }

    val fallbackBitmap = remember(app.packageName, cfg.iconStyleDark) {
        runCatching { app.icon.toBitmap(160, 160) }.getOrNull()
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(vertical = 6.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                pressed = true
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
                pressed = false
            }
    ) {
        Box(
            modifier = Modifier
                .size((58.dp * cfg.iconScale).coerceIn(46.dp, 68.dp))
                .clip(RoundedCornerShape(percent = (cfg.iconCorner * 100).toInt().coerceIn(30, 50)))
                .background(if (cfg.iconStyleDark) Color(0xFF1C1C1E) else Color.White.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            if (assetBitmap != null) {
                Image(
                    bitmap = assetBitmap.asImageBitmap(),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                )
            } else if (fallbackBitmap != null) {
                Image(
                    painter = BitmapPainter(fallbackBitmap),
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                )
            } else {
                Text("◎", color = Color.White, fontSize = 22.sp)
            }

            if (cfg.highlightsEnabled) {
                val angleRad = Math.toRadians(cfg.lightAngleDeg.toDouble())
                val dx = kotlin.math.cos(angleRad).toFloat()
                val dy = kotlin.math.sin(angleRad).toFloat()
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.12f)
                                ),
                                start = Offset(if (dx >= 0) 0f else 1000f, if (dy >= 0) 0f else 1000f),
                                end = Offset(if (dx >= 0) 1000f else 0f, if (dy >= 0) 1000f else 0f)
                            )
                        )
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
