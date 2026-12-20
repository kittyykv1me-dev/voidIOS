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
fun SearchBarPositionScreen(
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
        Text("Reset Search Bar Position", color = Color.White, fontSize = 20.sp)
        Text("VERTICAL OFFSET", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Text("${cfg.searchOffsetPx.toInt()} px", color = Color.White)
        Slider(
            value = cfg.searchOffsetPx,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.SEARCH_Y] = v } }
            },
            valueRange = -60f..60f
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Hide search capsule", color = Color.White, fontSize = 16.sp)
                Text(
                    "Hides the capsule on home screen (fades in on scroll or Edit Mode)",
                    color = Color.White.copy(0.6f),
                    fontSize = 11.sp
                )
            }
            Switch(
                checked = cfg.hideSearchCapsule,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.HIDE_SEARCH] = v } }
                }
            )
        }
    }
}
