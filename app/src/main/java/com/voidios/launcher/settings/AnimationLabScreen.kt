package com.voidios.launcher.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.LauncherPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val previewApps = listOf(
    "Photos" to Color(0xFF5E8BFF), "Camera" to Color(0xFFFF6B81), "Music" to Color(0xFFFF9F43), "Maps" to Color(0xFF2ED573),
    "Clock" to Color(0xFF9B59B6), "Notes" to Color(0xFF48DBFB), "Weather" to Color(0xFF54A0FF), "Calendar" to Color(0xFFFF6B6B),
    "Files" to Color(0xFFFFA502), "Mail" to Color(0xFF1DD1A1), "Settings" to Color(0xFFA55EEA), "Store" to Color(0xFF48DBFB),
    "Videos" to Color(0xFF5F27CD), "Health" to Color(0xFFFF6B81), "Books" to Color(0xFFFF9F43), "Wallet" to Color(0xFF10AC84),
    "Games" to Color(0xFF9B59B6), "Recorder" to Color(0xFF48DBFB), "Calculator" to Color(0xFF54A0FF), "Contacts" to Color(0xFFFF6B6B),
    "Tasks" to Color(0xFFFFA502), "News" to Color(0xFF1DD1A1), "Travel" to Color(0xFFA55EEA), "Home" to Color(0xFF48DBFB)
)

private enum class Channel(val label: String) {
    WIDTH("Width"), HEIGHT("Height"), CORNER("Corner radius"), ROTATION("Rotation"),
    H_POS("Horizontal position"), V_POS("Vertical position")
}

@Composable
fun AnimationLabScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope
) {
    var channel by remember { mutableStateOf(Channel.WIDTH) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Animation lab", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Column(
                Modifier
                    .width(210.dp)
                    .height(380.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF7C3AED), Color(0xFFBE185D))),
                        RoundedCornerShape(28.dp)
                    )
                    .border(1.dp, Color.White.copy(0.3f), RoundedCornerShape(28.dp))
                    .padding(10.dp)
            ) {
                Box(
                    Modifier
                        .width(64.dp)
                        .height(16.dp)
                        .background(Color.Black, RoundedCornerShape(10.dp))
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(10.dp))
                for (row in 0 until 6) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        for (col in 0 until 4) {
                            val item = previewApps[row * 4 + col]
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(30.dp).background(item.second, RoundedCornerShape(8.dp)))
                                Text(item.first, color = Color.White, fontSize = 6.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(4) {
                        Box(Modifier.size(28.dp).background(previewApps[it].second, RoundedCornerShape(8.dp)))
                    }
                }
            }
            Column(Modifier.padding(start = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("▶", "✕", "↺").forEach { sym ->
                    Box(
                        Modifier.size(44.dp).background(Color(0xFF2C2C2E), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text(sym, color = Color.White) }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(18.dp))
                .padding(4.dp)
        ) {
            Text(
                "Open settings",
                color = Color.White,
                modifier = Modifier
                    .weight(1f)
                    .background(Color(0xFF3A3A3C), RoundedCornerShape(14.dp))
                    .padding(10.dp)
            )
            Text(
                "Close settings",
                color = Color.White.copy(0.5f),
                modifier = Modifier.weight(1f).padding(10.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Text("Open duration · ${cfg.openDurationMs} ms", color = Color.White, fontSize = 16.sp)
            Slider(
                value = cfg.openDurationMs.toFloat(),
                onValueChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.OPEN_MS] = v.toInt() } }
                },
                valueRange = 120f..800f
            )
            Text("All channel percentages follow this duration.", color = Color.White.copy(0.6f), fontSize = 11.sp)
        }

        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Channel.entries.forEach { ch ->
                Text(
                    ch.label,
                    color = if (channel == ch) Color.White else Color.White.copy(0.6f),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .background(
                            if (channel == ch) Color(0xFF3A3A3C) else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { channel = ch }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFF1C1C1E), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Text(channel.label, color = Color.White, fontSize = 16.sp)
            val response = when (channel) {
                Channel.WIDTH -> cfg.widthResponse
                Channel.HEIGHT -> cfg.heightResponse
                Channel.CORNER -> cfg.cornerResponse
                Channel.ROTATION -> cfg.rotationResponse
                else -> cfg.widthResponse
            }
            Text("Response · $response", color = Color.White, fontSize = 14.sp)
            Text(
                "Higher values make the movement respond earlier within its time window.",
                color = Color.White.copy(0.6f),
                fontSize = 11.sp
            )
            Slider(
                value = response.toFloat(),
                onValueChange = { v ->
                    scope.launch {
                        prefs.update {
                            when (channel) {
                                Channel.WIDTH -> it[LauncherPrefs.K.W_RESP] = v.toInt()
                                Channel.HEIGHT -> it[LauncherPrefs.K.H_RESP] = v.toInt()
                                Channel.CORNER -> it[LauncherPrefs.K.C_RESP] = v.toInt()
                                Channel.ROTATION -> it[LauncherPrefs.K.R_RESP] = v.toInt()
                                else -> {}
                            }
                        }
                    }
                },
                valueRange = 50f..300f
            )
            Text("Damping · ${"%.2f".format(cfg.damping)}", color = Color.White, fontSize = 14.sp)
            Slider(
                value = cfg.damping,
                onValueChange = { v ->
                    scope.launch { prefs.update { it[LauncherPrefs.K.DAMPING] = v } }
                },
                valueRange = 0.5f..1.2f
            )
        }
    }
}
