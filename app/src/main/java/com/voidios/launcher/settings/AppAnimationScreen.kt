package com.voidios.launcher.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun AppAnimationScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope,
    onOpenLab: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("‹ App Animation", color = Color.White, fontSize = 20.sp)
        Text("APP ANIMATION CONFIGURATION", color = Color.White.copy(0.5f), fontSize = 11.sp)

        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Enable Animation", color = Color.White, fontSize = 17.sp)
                    Text(
                        "If disabled, apps will launch and close instantly without scaling effects",
                        color = Color.White.copy(0.55f),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = cfg.appAnimEnabled,
                    onCheckedChange = { v ->
                        scope.launch { prefs.update { it[LauncherPrefs.K.APP_ANIM] = v } }
                    }
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Advanced Texture", color = Color.White, fontSize = 17.sp)
                    Text(
                        "Zoom out workspace and dock during app animations",
                        color = Color.White.copy(0.55f),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = cfg.advancedTexture,
                    onCheckedChange = { v ->
                        scope.launch { prefs.update { it[LauncherPrefs.K.ADV_TEXTURE] = v } }
                    }
                )
            }
            Text("Zoom out", color = Color.White, fontSize = 15.sp)
            Text("${cfg.zoomOutPercent.toInt()}%", color = Color(0xFF3B82F6), fontSize = 14.sp)
            Slider(
                value = cfg.zoomOutPercent,
                onValueChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.ZOOM_OUT] = v } }
                },
                valueRange = 0f..25f
            )
        }

        Text("ANIMATION TUNING", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(22.dp))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Use new anim", color = Color.White, fontSize = 17.sp)
                    Text(
                        "Use the Open and Close settings saved in Animation Lab",
                        color = Color.White.copy(0.55f),
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = cfg.useNewAnim,
                    onCheckedChange = { v ->
                        scope.launch { prefs.update { it[LauncherPrefs.K.USE_NEW_ANIM] = v } }
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Animation Lab  ›",
                color = Color.White,
                fontSize = 17.sp,
                modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenLab).padding(vertical = 8.dp)
            )
        }

        Text("PRESETS & BACKUP", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Text(
            "Export Animation Preset  ›",
            color = Color.White,
            fontSize = 17.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(22.dp))
                .padding(16.dp)
        )
    }
}
