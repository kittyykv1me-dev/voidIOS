package com.voidios.launcher.lockscreen

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.VoidSpringSpecs

@Composable
fun IosLockscreen(
    cfg: LauncherConfig,
    onUnlocked: () -> Unit
) {
    var drag by remember { mutableFloatStateOf(0f) }
    val unlocked = drag > 260f
    val offset by animateFloatAsState(
        targetValue = if (unlocked) -1600f else 0f,
        animationSpec = VoidSpringSpecs.lockscreen(cfg.lockscreenDurationMs, cfg.lockscreenScale),
        label = "lockSwipe"
    )
    val scale by animateFloatAsState(
        targetValue = if (unlocked) 1.08f else 1f,
        animationSpec = VoidSpringSpecs.lockscreen(cfg.lockscreenDurationMs, cfg.lockscreenScale),
        label = "lockScale"
    )
    if (unlocked) {
        LaunchedEffect(Unit) { onUnlocked() }
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { translationY = offset; scaleX = scale; scaleY = scale }
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, amount -> drag += amount }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("2:32", color = Color.White.copy(0.9f), fontSize = 76.sp)
            Spacer(Modifier.height(20.dp))
            Text("Swipe up to unlock", color = Color.White.copy(0.65f), fontSize = 14.sp)
        }
    }
}
