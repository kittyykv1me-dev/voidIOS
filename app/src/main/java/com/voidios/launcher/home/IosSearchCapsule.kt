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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IosSearchCapsule(
    offsetPx: Float,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .offset(y = (offsetPx / 3f).dp)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .width(96.dp)
                .height(30.dp)
                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
                .border(0.6.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text("search", color = Color.White, fontSize = 13.sp)
        }
        Box(
            Modifier
                .size(30.dp)
                .background(Color.White.copy(alpha = 0.14f), CircleShape)
                .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text("⬡", color = Color.White, fontSize = 14.sp)
        }
    }
}
