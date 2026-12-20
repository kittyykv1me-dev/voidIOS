package com.voidios.launcher.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.AppInfo
import com.voidios.launcher.core.LauncherConfig

@Composable
fun Ios26HomeScreen(
    cfg: LauncherConfig,
    apps: List<AppInfo>,
    dockApps: List<AppInfo>,
    onOpenApp: (AppInfo) -> Unit,
    onPullDown: (Boolean) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSiri: () -> Unit
) {
    val pager = rememberPagerState(pageCount = { 2 })
    var pullAccum by remember { mutableFloatStateOf(0f) }
    var pullLeft by remember { mutableStateOf(true) }

    Box(Modifier.fillMaxSize()) {
        WallpaperBackground(cfg)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp)
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { offset -> pullLeft = offset.x < size.width / 2f },
                        onVerticalDrag = { _, drag ->
                            pullAccum += drag
                            if (pullAccum > 140f) {
                                pullAccum = 0f
                                onPullDown(pullLeft)
                            }
                        },
                        onDragEnd = { pullAccum = 0f }
                    )
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(26.dp))
            IosStatusBar()
            Spacer(Modifier.height(12.dp))
            IosWidgets(cfg)
            Spacer(Modifier.height(14.dp))

            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f),
                pageSpacing = 16.dp
            ) { page ->
                val list = if (page == 0) apps.take(cfg.columns * cfg.rows) else apps.drop(cfg.columns * cfg.rows)
                IosAppGrid(apps = list, cfg = cfg, onOpen = onOpenApp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(2) { i ->
                    Box(
                        Modifier
                            .size(width = if (pager.currentPage == i) 18.dp else 6.dp, height = 6.dp)
                            .background(
                                if (pager.currentPage == i) Color.White else Color.White.copy(0.45f),
                                CircleShape
                            )
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            if (!cfg.hideSearchCapsule) {
                IosSearchCapsule(offsetPx = cfg.searchOffsetPx, onClick = onOpenSearch)
            }

            Spacer(Modifier.height(12.dp))

            IosDock(
                apps = dockApps,
                cfg = cfg,
                modifier = Modifier.offset(y = cfg.dockVerticalOffsetDp.dp),
                onOpen = onOpenApp
            )

            Spacer(Modifier.height(10.dp))
        }

        SiriOrbOverlay(onTap = onOpenSiri)
    }
}

@Composable
private fun IosStatusBar() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("3:19", color = Color.White, fontSize = 16.sp)
        Box(Modifier.size(width = 86.dp, height = 26.dp).background(Color.Black, RoundedCornerShape(16.dp)))
        Text("77%", color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun IosAppGrid(
    apps: List<AppInfo>,
    cfg: LauncherConfig,
    onOpen: (AppInfo) -> Unit
) {
    val cols = cfg.columns.coerceIn(3, 5)
    val rows = cfg.rows.coerceIn(3, 6)
    val pageApps = apps.take(cols * rows)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        pageApps.chunked(cols).forEach { rowApps ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                rowApps.forEach { app -> IosAppIcon(app, cfg) { onOpen(app) } }
                repeat(cols - rowApps.size) { Spacer(Modifier.width(60.dp)) }
            }
        }
    }
}

@Composable
private fun WallpaperBackground(cfg: LauncherConfig) {
    val context = LocalContext.current
    val defaultColors = listOf(Color(0xFF6D28D9), Color(0xFF9333EA), Color(0xFF3B0764), Color(0xFF1E1B4B))

    if (cfg.wallpaperUri.startsWith("asset:")) {
        val bmp = remember(cfg.wallpaperUri) {
            runCatching {
                context.assets.open(cfg.wallpaperUri.removePrefix("asset:")).use {
                    android.graphics.BitmapFactory.decodeStream(it)
                }
            }.getOrNull()
        }
        if (bmp != null) {
            Box(Modifier.fillMaxSize()) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = cfg.wallpaperDarken.coerceIn(0f, 0.7f)))
                )
            }
            return
        }
    }

    val colors = remember(cfg.wallpaperUri) {
        if (cfg.wallpaperUri.isBlank()) defaultColors
        else cfg.wallpaperUri.split(",").mapNotNull {
            runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull()
        }.ifEmpty { defaultColors }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
            .background(Color.Black.copy(alpha = cfg.wallpaperDarken.coerceIn(0f, 0.7f)))
    )
}
