package com.voidios.launcher.lockscreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.SwipeAction

@Composable
fun PullDownActionPicker(
    leftSide: Boolean,
    selected: SwipeAction,
    onSelect: (SwipeAction) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFF1C1C1E), RoundedCornerShape(26.dp))
            .padding(18.dp)
    ) {
        Text(if (leftSide) "Left Swipe Action" else "Right Swipe Action", color = Color.White, fontSize = 20.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            "Select what happens when pulling down from this area:",
            color = Color.White.copy(0.6f),
            fontSize = 13.sp
        )
        Spacer(Modifier.height(12.dp))
        SwipeAction.entries.forEach { action ->
            Row(
                Modifier.fillMaxWidth().clickable { onSelect(action) }.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected == action, onClick = { onSelect(action) })
                Spacer(Modifier.width(8.dp))
                Text(action.title, color = Color.White, fontSize = 16.sp)
            }
        }
    }
}
