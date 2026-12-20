package com.voidios.launcher.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LauncherConfig
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IosWidgets(cfg: LauncherConfig) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            Modifier
                .weight(1f)
                .aspectRatio(1.04f)
                .background(Color(0xFF8E9AAF).copy(alpha = 0.82f), RoundedCornerShape(28.dp))
                .padding(14.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Budapest", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("☁", color = Color.White, fontSize = 16.sp)
            }
            Text("6°", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(4.dp))
            Row {
                Column(Modifier.weight(1f)) {
                    Text("Precipitation", color = Color.White.copy(0.8f), fontSize = 10.sp)
                    Text("3,4 mm today", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Text("Wind", color = Color.White.copy(0.8f), fontSize = 10.sp)
                    Text("11 km/h", color = Color.White, fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("↑9°", color = Color.White, fontSize = 11.sp)
                    Text("↓4°", color = Color.White, fontSize = 11.sp)
                }
            }
        }

        Box(
            Modifier
                .weight(1f)
                .aspectRatio(1.04f)
                .background(Color(0xFF111114), RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .background(Color.White, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                AnalogClockCanvas()
            }
        }
    }
}

@Composable
private fun AnalogClockCanvas() {
    Canvas(Modifier.fillMaxSize().padding(10.dp)) {
        val c = center
        val r = size.minDimension / 2f
        drawCircle(Color.Black.copy(0.12f), radius = r, center = c, style = Stroke(1.5f))

        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val inner = r * 0.82f
            val outer = r * 0.93f
            drawLine(
                Color.Black,
                Offset(c.x + cos(angle).toFloat() * inner, c.y + sin(angle).toFloat() * inner),
                Offset(c.x + cos(angle).toFloat() * outer, c.y + sin(angle).toFloat() * outer),
                strokeWidth = if (i % 3 == 0) 2.5f else 1.2f
            )
        }

        val hourAngle = Math.toRadians((3 * 30 + 19 * 0.5 - 90))
        val minAngle = Math.toRadians((19 * 6 - 90))
        val secAngle = Math.toRadians((-90).toDouble())

        drawLine(
            Color.Black,
            c,
            Offset(c.x + cos(hourAngle).toFloat() * r * 0.48f, c.y + sin(hourAngle).toFloat() * r * 0.48f),
            strokeWidth = 5f
        )
        drawLine(
            Color.Black,
            c,
            Offset(c.x + cos(minAngle).toFloat() * r * 0.70f, c.y + sin(minAngle).toFloat() * r * 0.70f),
            strokeWidth = 3.5f
        )
        drawLine(
            Color(0xFFF59E0B),
            c,
            Offset(c.x + cos(secAngle).toFloat() * r * 0.78f, c.y + sin(secAngle).toFloat() * r * 0.78f),
            strokeWidth = 1.2f
        )
        drawCircle(Color.Black, 4f, c)
    }
}
