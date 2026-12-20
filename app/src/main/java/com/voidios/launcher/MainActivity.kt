package com.voidios.launcher

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.voidios.launcher.core.*
import com.voidios.launcher.drawer.IosDrawerScreen
import com.voidios.launcher.home.Ios26HomeScreen
import com.voidios.launcher.lockscreen.IosLockscreen
import com.voidios.launcher.settings.*
import com.voidios.launcher.system.IosControlCenter
import com.voidios.launcher.system.WallpaperStudioScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SystemAnimSuppressor.suppressActivityTransition(this)
        val prefs = LauncherPrefs(applicationContext)
        val pm = applicationContext.packageManager
        val scope = lifecycleScope
        val activity = this

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                val cfg by prefs.config.collectAsState(initial = LauncherConfig())
                val nav = rememberNavController()
                var locked by remember { mutableStateOf(false) }
                var showDrawer by remember { mutableStateOf(false) }
                var showCC by remember { mutableStateOf(false) }

                val apps = remember {
                    pm.queryIntentActivities(
                        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                        0
                    ).map { ri ->
                        AppInfo(
                            packageName = ri.activityInfo.packageName,
                            activityName = ri.activityInfo.name,
                            label = ri.loadLabel(pm).toString(),
                            icon = ri.loadIcon(pm)
                        )
                    }.sortedBy { it.label }
                }

                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    when {
                        locked -> IosLockscreen(cfg) { locked = false }
                        showCC -> IosControlCenter { showCC = false }
                        showDrawer -> IosDrawerScreen(
                            cfg = cfg,
                            apps = apps,
                            onOpen = { app ->
                                showDrawer = false
                                val intent = Intent().setClassName(app.packageName, app.activityName)
                                SystemAnimSuppressor.launchWithoutSystemAnim(activity, intent)
                            },
                            onOpenSettings = {
                                showDrawer = false
                                nav.navigate("settings")
                            }
                        )
                        else -> NavHost(nav, startDestination = "home") {
                            composable("home") {
                                Ios26HomeScreen(
                                    cfg = cfg,
                                    apps = apps,
                                    dockApps = apps.takeLast(4),
                                    onOpenApp = { app ->
                                        val intent = Intent().setClassName(app.packageName, app.activityName)
                                        SystemAnimSuppressor.launchWithoutSystemAnim(activity, intent)
                                    },
                                    onPullDown = { left ->
                                        val action = if (left) cfg.leftSwipeAction else cfg.rightSwipeAction
                                        when (action) {
                                            SwipeAction.BUILTIN_LOCK -> locked = true
                                            SwipeAction.BUILTIN_CC -> showCC = true
                                            SwipeAction.SEARCH -> showDrawer = true
                                            SwipeAction.SYSTEM_NOTIF -> activity.startActivity(
                                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            )
                                            SwipeAction.SYSTEM_CC -> activity.startActivity(
                                                Intent(Settings.ACTION_SETTINGS)
                                            )
                                            SwipeAction.NOTHING -> Unit
                                        }
                                    },
                                    onOpenSearch = { showDrawer = true },
                                    onOpenDrawer = { showDrawer = true },
                                    onOpenSiri = { showDrawer = true }
                                )
                            }
                            composable("settings") {
                                SettingsHomeScreen(
                                    onBack = { nav.popBackStack() },
                                    onNavigate = { route -> nav.navigate(route) }
                                )
                            }
                            composable("animation_lab") { AnimationLabScreen(cfg, prefs, scope) }
                            composable("app_animation") {
                                AppAnimationScreen(cfg, prefs, scope) { nav.navigate("animation_lab") }
                            }
                            composable("dock") { DockCustomizationScreen(cfg, prefs, scope) }
                            composable("search") { SearchBarPositionScreen(cfg, prefs, scope) }
                            composable("highlights") { IconHighlightsScreen(cfg, prefs, scope) }
                            composable("swipe") { SwipeActionsScreen(cfg, prefs, scope) }
                            composable("wallpaper") { WallpaperStudioScreen(cfg, prefs, scope) }
                        }
                    }
                }
            }
        }
    }
}
