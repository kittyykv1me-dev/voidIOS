package com.voidios.launcher.system

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.LauncherPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val ios26Wallpapers = listOf(
    listOf(Color(0xFF6D28D9), Color(0xFF9333EA), Color(0xFF1E1B4B)),
    listOf(Color(0xFF0EA5E9), Color(0xFF6366F1), Color(0xFF0F172A)),
    listOf(Color(0xFFEC4899), Color(0xFF8B5CF6), Color(0xFF1E1B4B)),
    listOf(Color(0xFF10B981), Color(0xFF0EA5E9), Color(0xFF0F172A)),
    listOf(Color(0xFFF97316), Color(0xFFDC2626), Color(0xFF1C1917)),
    listOf(Color(0xFF64748B), Color(0xFF334155), Color(0xFF020617)),
    listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFF7C2D12)),
    listOf(Color(0xFFA7F3D0), Color(0xFF34D399), Color(0xFF064E3B)),
    listOf(Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF0C4A6E)),
    listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF020617))
)

@Composable
fun WallpaperStudioScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope
) {
    val context = LocalContext.current
    val assetWallpapers = remember {
        context.assets.list("wallpapers")?.sorted() ?: emptyList()
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0F))
            .padding(16.dp)
    ) {
        Text("Wallpaper Studio · iOS 26", color = Color.White, fontSize = 22.sp)
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(assetWallpapers) { file ->
                val bmp = remember(file) {
                    runCatching {
                        context.assets.open("wallpapers/$file").use {
                            android.graphics.BitmapFactory.decodeStream(it)
                        }
                    }.getOrNull()
                }
                Box(
                    Modifier
                        .aspectRatio(0.56f)
                        .background(Color.Black, RoundedCornerShape(16.dp))
                        .border(
                            if (cfg.wallpaperUri == "asset:wallpapers/$file") 2.dp else 1.dp,
                            if (cfg.wallpaperUri == "asset:wallpapers/$file") Color(0xFF3B82F6) else Color.White.copy(0.25f),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            scope.launch {
                                prefs.update { it[LauncherPrefs.K.WALLPAPER] = "asset:wallpapers/$file" }
                            }
                        }
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            items(ios26Wallpapers) { colors ->
                Box(
                    Modifier
                        .aspectRatio(0.56f)
                        .background(Brush.verticalGradient(colors), RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(0.25f), RoundedCornerShape(16.dp))
                        .clickable {
                            val hex = colors.joinToString(",") {
                                String.format("#%06X", it.toArgb() and 0xFFFFFF)
                            }
                            scope.launch {
                                prefs.update { it[LauncherPrefs.K.WALLPAPER] = hex }
                            }
                        }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Parallax", color = Color.White, modifier = Modifier.weight(1f))
            Switch(
                checked = cfg.wallpaperParallax,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.WP_PARALLAX] = v } }
                }
            )
        }
        Text("Blur: ${"%.1f".format(cfg.wallpaperBlurPx)}", color = Color.White)
        Slider(
            value = cfg.wallpaperBlurPx,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.WP_BLUR] = v } }
            },
            valueRange = 0f..24f
        )
        Text("Darken: ${"%.1f".format(cfg.wallpaperDarken)}", color = Color.White)
        Slider(
            value = cfg.wallpaperDarken,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.WP_DARKEN] = v } }
            },
            valueRange = 0f..0.7f
        )
    }
}
