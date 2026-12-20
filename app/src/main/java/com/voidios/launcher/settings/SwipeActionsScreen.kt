package com.voidios.launcher.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.voidios.launcher.core.LauncherConfig
import com.voidios.launcher.core.LauncherPrefs
import com.voidios.launcher.lockscreen.PullDownActionPicker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun SwipeActionsScreen(
    cfg: LauncherConfig,
    prefs: LauncherPrefs,
    scope: CoroutineScope
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PullDownActionPicker(
            leftSide = true,
            selected = cfg.leftSwipeAction,
            onSelect = { action ->
                scope.launch { prefs.update { it[LauncherPrefs.K.LEFT_SWIPE] = action.ordinal } }
            }
        )
        PullDownActionPicker(
            leftSide = false,
            selected = cfg.rightSwipeAction,
            onSelect = { action ->
                scope.launch { prefs.update { it[LauncherPrefs.K.RIGHT_SWIPE] = action.ordinal } }
            }
        )
    }
}
