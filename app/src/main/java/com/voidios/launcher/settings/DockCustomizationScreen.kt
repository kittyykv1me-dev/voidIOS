package com.voidios.launcher.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.LauncherPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun DockCustomizationScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Reset Dock customization", color = Color.White, fontSize = 20.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Show dock background", color = Color.White, fontSize = 16.sp)
                Text("Show or hide the dock's glass backdrop", color = Color.White.copy(0.6f), fontSize = 12.sp)
            }
            Switch(
                checked = cfg.dockBackdrop,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.DOCK_BG] = v } }
                }
            )
        }
        Text("Dock corner radius · ${(cfg.dockCornerRadius * 100).toInt()}%", color = Color.White)
        Slider(
            value = cfg.dockCornerRadius,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.DOCK_RADIUS] = v } }
            },
            valueRange = 0f..0.5f
        )
        Text("Dock vertical offset · ${cfg.dockVerticalOffsetDp.toInt()} dp", color = Color.White)
        Slider(
            value = cfg.dockVerticalOffsetDp,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.DOCK_Y] = v } }
            },
            valueRange = -40f..40f
        )
    }
}
