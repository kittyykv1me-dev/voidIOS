package com.voidios.launcher.system

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LiquidGlassSurface

@Composable
fun IosControlCenter(onClose: () -> Unit) {
    var brightness by remember { mutableFloatStateOf(0.75f) }
    var volume by remember { mutableFloatStateOf(0.5f) }

    Box(Modifier.fillMaxSize().clickable { onClose() }) {
        Column(
            Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Control Center", color = Color.White, fontSize = 22.sp)

            LiquidGlassSurface(Modifier.fillMaxWidth().height(120.dp), corner = 28.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Brightness", color = Color.White, fontSize = 14.sp)
                    Slider(value = brightness, onValueChange = { brightness = it })
                }
            }

            LiquidGlassSurface(Modifier.fillMaxWidth().height(120.dp), corner = 28.dp) {
                Column(Modifier.padding(16.dp)) {
                    Text("Volume", color = Color.White, fontSize = 14.sp)
                    Slider(value = volume, onValueChange = { volume = it })
                }
            }

            Spacer(Modifier.weight(1f))
            Text("Tap anywhere to close", color = Color.White.copy(0.6f), fontSize = 13.sp)
        }
    }
}
