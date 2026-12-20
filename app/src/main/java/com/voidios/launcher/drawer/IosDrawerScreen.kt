package com.voidios.launcher.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.AppInfo
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.home.IosAppIcon

@Composable
fun IosDrawerScreen(
    cfg: LauncherConfig,
    apps: List<AppInfo>,
    onOpen: (AppInfo) -> Unit,
    onOpenSettings: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, apps) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF1B1230).copy(alpha = 0.94f))
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Suggestions", color = Color.White, fontSize = 18.sp)
            Text("Show More", color = Color.White.copy(0.7f), fontSize = 14.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White.copy(0.14f), RoundedCornerShape(22.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            filtered.take(4).forEach { app ->
                IosAppIcon(app, cfg) { onOpen(app) }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("App Actions", color = Color.White, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(filtered.size) { i ->
                val app = filtered[i]
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💬", fontSize = 20.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Новое сообщение", color = Color.White, fontSize = 15.sp)
                        Text(app.label, color = Color.White.copy(0.6f), fontSize = 12.sp)
                    }
                    Text("↗", color = Color.White.copy(0.7f))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color.White.copy(0.12f), RoundedCornerShape(24.dp))
                .border(0.6.dp, Color.White.copy(0.3f), RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🔍", color = Color.White)
            Spacer(Modifier.width(8.dp))
            Text(
                if (query.isEmpty()) "search" else query,
                color = if (query.isEmpty()) Color.White.copy(0.5f) else Color.White,
                modifier = Modifier.weight(1f)
            )
            if (query.isNotEmpty()) {
                Text("✕", color = Color.White, modifier = Modifier.padding(4.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "⚙ Настройки",
            color = Color.White,
            fontSize = 15.sp,
            modifier = Modifier.clickable(onClick = onOpenSettings).padding(vertical = 8.dp)
        )
    }
}
