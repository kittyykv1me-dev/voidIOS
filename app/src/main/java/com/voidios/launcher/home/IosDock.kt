package com.voidios.launcher.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.voidios.launcher.core.AppInfo
import com.voidios.launcher.core.LauncherConfig

@Composable
fun IosDock(
    apps: List<AppInfo>,
    cfg: LauncherConfig,
    modifier: Modifier = Modifier,
    onOpen: (AppInfo) -> Unit = {}
) {
    val radius = (cfg.dockCornerRadius * 100f).coerceIn(20f, 50f)
    val shape = RoundedCornerShape(percent = radius.toInt())
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(84.dp)
            .then(
                if (cfg.dockBackdrop) {
                    Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.10f)
                                )
                            ),
                            shape
                        )
                        .border(0.6.dp, Color.White.copy(alpha = 0.32f), shape)
                } else Modifier
            )
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        apps.take(4).forEach { app ->
            IosAppIcon(app = app, cfg = cfg, onClick = { onOpen(app) })
        }
    }
}
