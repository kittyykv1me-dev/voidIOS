package com.voidios.launcher.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsHomeScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        "Animation Lab" to "animation_lab",
        "App Animation" to "app_animation",
        "Dock customization" to "dock",
        "Search Bar Position" to "search",
        "Icon highlights" to "highlights",
        "Swipe actions" to "swipe",
        "Wallpaper Studio" to "wallpaper"
    )
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "‹ Back",
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.clickable(onClick = onBack).padding(vertical = 8.dp)
        )
        Text("VoidIOS Settings", color = Color.White, fontSize = 26.sp)
        Spacer(Modifier.height(16.dp))
        items.forEach { (title, route) ->
            Text(
                title,
                color = Color.White,
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(route) }
                    .padding(vertical = 14.dp)
            )
        }
    }
}
