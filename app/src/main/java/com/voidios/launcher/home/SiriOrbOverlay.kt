package com.voidios.launcher.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SiriOrbOverlay(onTap: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
        Row(
            modifier = Modifier
                .padding(bottom = 28.dp)
                .width(320.dp)
                .height(58.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF1F2937).copy(0.88f),
                            Color(0xFF111827).copy(0.92f),
                            Color(0xFF312E81).copy(0.85f)
                        )
                    ),
                    RoundedCornerShape(30.dp)
                )
                .border(0.8.dp, Color.White.copy(0.25f), RoundedCornerShape(30.dp))
                .clickable(onClick = onTap)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.size(40.dp).background(Color(0xFF374151).copy(0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("⌨", color = Color.White, fontSize = 16.sp) }

            Text("I'm listening...", color = Color.White.copy(0.92f), fontSize = 14.sp)

            Box(
                Modifier.size(40.dp).background(Color(0xFF374151).copy(0.9f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Text("📷", fontSize = 15.sp) }
        }
    }
}
