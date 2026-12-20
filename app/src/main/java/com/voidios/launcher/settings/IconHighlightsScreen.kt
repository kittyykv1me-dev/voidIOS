package com.voidios.launcher.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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

private val highlightColors = listOf(
    Color.White,
    Color(0xFF7DD3FC),
    Color(0xFFD8B4FE),
    Color(0xFFF9A8D4),
    Color(0xFFFEF08A),
    Color(0xFF99F6E4)
)

@Composable
fun IconHighlightsScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Icon highlights", color = Color.White, fontSize = 24.sp)
        Text("Reset Defaults", color = Color(0xFF3B82F6), fontSize = 13.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable Highlights", color = Color.White, modifier = Modifier.weight(1f), fontSize = 16.sp)
            Switch(
                checked = cfg.highlightsEnabled,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.HL_ENABLED] = v } }
                }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark iOS 26 icons", color = Color.White, modifier = Modifier.weight(1f), fontSize = 16.sp)
            Switch(
                checked = cfg.iconStyleDark,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.ICON_DARK] = v } }
                }
            )
        }
        Text("LIGHT DIRECTION", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Use Gyroscope", color = Color.White, modifier = Modifier.weight(1f), fontSize = 16.sp)
            Switch(
                checked = cfg.useGyroscope,
                onCheckedChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.HL_GYRO] = v } }
                }
            )
        }
        Box(
            Modifier
                .size(130.dp)
                .background(Color(0xFFD1D5DB), CircleShape)
                .border(1.dp, Color.White.copy(0.4f), CircleShape)
                .align(Alignment.CenterHorizontally),
            contentAlignment = Alignment.Center
        ) {
            Text("↓", color = Color(0xFF2563EB), fontSize = 36.sp)
        }
        Text(
            "${cfg.lightAngleDeg.toInt()}°",
            color = Color.White,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Slider(
            value = cfg.lightAngleDeg,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.HL_ANGLE] = v } }
            },
            valueRange = 0f..360f
        )
        Text("HIGHLIGHT WIDTH", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Text("${"%.2f".format(cfg.highlightWidthDp)} dp", color = Color.White)
        Slider(
            value = cfg.highlightWidthDp,
            onValueChange = { v ->
                scope.launch { prefs.update { it[LauncherPrefs.K.HL_WIDTH] = v } }
            },
            valueRange = 0.1f..2.0f
        )
        Text("HIGHLIGHT COLOR", color = Color.White.copy(0.5f), fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            highlightColors.forEachIndexed { idx, c ->
                Box(
                    Modifier
                        .size(36.dp)
                        .background(c, CircleShape)
                        .border(
                            width = if (cfg.highlightColorIndex == idx) 2.dp else 0.dp,
                            color = Color(0xFF3B82F6),
                            shape = CircleShape
                        )
                        .clickable {
                            scope.launch { prefs.update { it[LauncherPrefs.K.HL_COLOR] = idx } }
                        }
                )
            }
        }
    }
}
