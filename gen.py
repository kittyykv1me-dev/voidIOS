import os, random
from PIL import Image, ImageDraw, ImageFilter

files = {
"settings.gradle.kts": """pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "VoidIOS"
include(":app")
""",

"build.gradle.kts": """plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
""",

"gradle.properties": """org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
""",

"app/build.gradle.kts": """plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.voidios.launcher"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.voidios.launcher"
        minSdk = 31
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0-ios26"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    val bom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(bom)
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
}
""",

"app/src/main/AndroidManifest.xml": """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
    <application
        android:allowBackup="true"
        android:icon="@drawable/ic_launcher"
        android:label="VoidIOS"
        android:supportsRtl="true"
        android:theme="@android:style/Theme.Material.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTask"
            android:screenOrientation="portrait"
            android:stateNotNeeded="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.HOME" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
""",

"app/src/main/res/drawable/ic_launcher.xml": """<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp"
    android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#6D28D9" android:pathData="M0,0h108v108h-108z"/>
    <path android:fillColor="#FFFFFF" android:pathData="M54,24a30,30 0 1,0 0.1,0zM54,34a20,20 0 1,1 -0.1,0z"/>
</vector>
""",

"app/src/main/java/com/voidios/launcher/MainActivity.kt": r"""
package com.voidios.launcher

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap

data class AppItem(val pkg: String, val act: String, val label: String, val icon: Drawable)
data class Cfg(
    val darkIcons: Boolean = false,
    val dockBg: Boolean = true,
    val dockRadius: Float = 49f,
    val dockY: Float = -15f,
    val searchY: Float = 0f,
    val hideSearch: Boolean = false,
    val hlOn: Boolean = true,
    val hlAngle: Float = 90f,
    val openMs: Int = 320,
    val closeMs: Int = 260,
    val lockMs: Int = 340,
    val damping: Float = 1.0f,
    val zoomOut: Float = 14f,
    val appAnim: Boolean = true,
    val advTexture: Boolean = true,
    val leftAction: Int = 5,
    val rightAction: Int = 4,
    val wallpaper: String = "",
    val darken: Float = 0f
)

enum class Screen { HOME, DRAWER, SETTINGS, ANIM_LAB, APP_ANIM, DOCK, SEARCH, HIGHLIGHTS, SWIPE, WALLPAPER, LOCK, CC }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
        val prefs = getSharedPreferences("voidios", Context.MODE_PRIVATE)
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).map {
            AppItem(it.activityInfo.packageName, it.activityInfo.name, it.loadLabel(packageManager).toString(), it.loadIcon(packageManager))
        }.sortedBy { it.label }
        val hostCtx = this

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var screen by remember { mutableStateOf(Screen.HOME) }
                var cfg by remember {
                    mutableStateOf(
                        Cfg(
                            darkIcons = prefs.getBoolean("darkIcons", false),
                            dockBg = prefs.getBoolean("dockBg", true),
                            dockRadius = prefs.getFloat("dockRadius", 49f),
                            dockY = prefs.getFloat("dockY", -15f),
                            searchY = prefs.getFloat("searchY", 0f),
                            hideSearch = prefs.getBoolean("hideSearch", false),
                            hlOn = prefs.getBoolean("hlOn", true),
                            hlAngle = prefs.getFloat("hlAngle", 90f),
                            openMs = prefs.getInt("openMs", 320),
                            closeMs = prefs.getInt("closeMs", 260),
                            lockMs = prefs.getInt("lockMs", 340),
                            damping = prefs.getFloat("damping", 1.0f),
                            zoomOut = prefs.getFloat("zoomOut", 14f),
                            appAnim = prefs.getBoolean("appAnim", true),
                            advTexture = prefs.getBoolean("advTexture", true),
                            leftAction = prefs.getInt("leftAction", 5),
                            rightAction = prefs.getInt("rightAction", 4),
                            wallpaper = prefs.getString("wallpaper", "") ?: "",
                            darken = prefs.getFloat("darken", 0f)
                        )
                    )
                }
                fun save(n: Cfg) {
                    cfg = n
                    prefs.edit()
                        .putBoolean("darkIcons", n.darkIcons).putBoolean("dockBg", n.dockBg)
                        .putFloat("dockRadius", n.dockRadius).putFloat("dockY", n.dockY)
                        .putFloat("searchY", n.searchY).putBoolean("hideSearch", n.hideSearch)
                        .putBoolean("hlOn", n.hlOn).putFloat("hlAngle", n.hlAngle)
                        .putInt("openMs", n.openMs).putInt("closeMs", n.closeMs)
                        .putInt("lockMs", n.lockMs).putFloat("damping", n.damping)
                        .putFloat("zoomOut", n.zoomOut).putBoolean("appAnim", n.appAnim)
                        .putBoolean("advTexture", n.advTexture)
                        .putInt("leftAction", n.leftAction).putInt("rightAction", n.rightAction)
                        .putString("wallpaper", n.wallpaper).putFloat("darken", n.darken).apply()
                }

                val launchApp: (AppItem) -> Unit = { app ->
                    val opts = ActivityOptions.makeCustomAnimation(hostCtx, 0, 0).toBundle()
                    runCatching {
                        hostCtx.startActivity(Intent().setClassName(app.pkg, app.act), opts)
                    }
                }

                when (screen) {
                    Screen.HOME -> HomeScreen(cfg, apps, launchApp,
                        onLeft = { screen = actionScreen(cfg.leftAction) },
                        onRight = { screen = actionScreen(cfg.rightAction) },
                        onSearch = { screen = Screen.DRAWER },
                        onOrb = { screen = Screen.DRAWER })
                    Screen.DRAWER -> DrawerScreen(cfg, apps, launchApp, { screen = Screen.SETTINGS }, { screen = Screen.HOME })
                    Screen.LOCK -> LockScreen(cfg, { screen = Screen.HOME })
                    Screen.CC -> ControlCenter({ screen = Screen.HOME })
                    Screen.SETTINGS -> SettingsHome({ screen = Screen.HOME }) { screen = it }
                    Screen.ANIM_LAB -> AnimLab(cfg, ::save) { screen = Screen.SETTINGS }
                    Screen.APP_ANIM -> AppAnimScreen(cfg, ::save) { screen = Screen.ANIM_LAB }
                    Screen.DOCK -> DockScreen(cfg, ::save) { screen = Screen.SETTINGS }
                    Screen.SEARCH -> SearchScreen(cfg, ::save) { screen = Screen.SETTINGS }
                    Screen.HIGHLIGHTS -> HighlightsScreen(cfg, ::save) { screen = Screen.SETTINGS }
                    Screen.SWIPE -> SwipeScreen(cfg, ::save) { screen = Screen.SETTINGS }
                    Screen.WALLPAPER -> WallpaperScreen(cfg, ::save, hostCtx) { screen = Screen.SETTINGS }
                }
            }
        }
    }
}

fun actionScreen(a: Int) = when (a) {
    1 -> Screen.DRAWER
    2 -> Screen.LOCK
    3 -> Screen.CC
    4 -> Screen.CC
    5 -> Screen.LOCK
    else -> Screen.HOME
}

@Composable
fun HomeScreen(cfg: Cfg, apps: List<AppItem>, onOpen: (AppItem) -> Unit, onLeft: () -> Unit, onRight: () -> Unit, onSearch: () -> Unit, onOrb: () -> Unit) {
    var pull by remember { mutableFloatStateOf(0f) }
    val zoom by animateFloatAsState(
        targetValue = if (cfg.advTexture) 1f - cfg.zoomOut / 100f else 1f,
        animationSpec = spring(dampingRatio = cfg.damping, stiffness = (cfg.openMs * 0.9f).coerceAtLeast(80f)),
        label = "z"
    )
    Box(Modifier.fillMaxSize().graphicsLayer { scaleX = zoom; scaleY = zoom }) {
        WallpaperLayer(cfg)
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(28.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("3:19", color = Color.White, fontSize = 16.sp)
                Box(Modifier.size(86.dp, 26.dp).background(Color.Black, RoundedCornerShape(16.dp)))
                Text("77%", color = Color.White, fontSize = 14.sp)
            }
            Spacer(Modifier.height(12.dp))
            WidgetsRow()
            Spacer(Modifier.height(14.dp))
            Box(
                Modifier.weight(1f).fillMaxWidth().pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { off -> pull = if (off.x < size.width / 2) -1f else 1f },
                        onVerticalDrag = { _, d ->
                            if (d > 100f) { if (pull < 0) onLeft() else onRight(); pull = 0f }
                        }
                    )
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    apps.take(16).chunked(4).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            row.forEach { app -> IosIcon(app, cfg) { onOpen(app) } }
                        }
                    }
                }
            }
            Row(Modifier.align(Alignment.CenterHorizontally), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    Box(Modifier.size(if (i == 0) 18.dp else 6.dp, 6.dp).background(if (i == 0) Color.White else Color.White.copy(0.4f), CircleShape))
                }
            }
            Spacer(Modifier.height(10.dp))
            if (!cfg.hideSearch) {
                Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.width(96.dp).height(30.dp).background(Color.White.copy(0.14f), RoundedCornerShape(50)).border(0.6.dp, Color.White.copy(0.35f), RoundedCornerShape(50)).clickable { onSearch() }, contentAlignment = Alignment.Center) {
                        Text("search", color = Color.White, fontSize = 13.sp)
                    }
                    Box(Modifier.size(30.dp).background(Color.White.copy(0.14f), CircleShape).border(0.6.dp, Color.White.copy(0.35f), CircleShape).clickable { onSearch() }, contentAlignment = Alignment.Center) {
                        Text("⬡", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            val r = RoundedCornerShape(percent = cfg.dockRadius.toInt().coerceIn(20, 50))
            Row(
                Modifier.fillMaxWidth().height(84.dp).offset(y = cfg.dockY.dp)
                    .then(if (cfg.dockBg) Modifier.background(Brush.verticalGradient(listOf(Color.White.copy(0.20f), Color.White.copy(0.08f))), r).border(0.6.dp, Color.White.copy(0.3f), r) else Modifier)
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
            ) {
                apps.takeLast(4).forEach { app -> IosIcon(app, cfg) { onOpen(app) } }
            }
            Spacer(Modifier.height(8.dp))
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Row(
                Modifier.padding(bottom = 18.dp).width(280.dp).height(46.dp)
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1F2937).copy(0.9f), Color(0xFF312E81).copy(0.9f))), RoundedCornerShape(25.dp))
                    .clickable { onOrb() }, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) { Text("I'm listening...", color = Color.White, fontSize = 14.sp) }
        }
    }
}

@Composable
fun WallpaperLayer(cfg: Cfg) {
    val ctx = LocalContext.current
    val bmp = remember(cfg.wallpaper) {
        if (cfg.wallpaper.startsWith("asset:")) runCatching {
            ctx.assets.open(cfg.wallpaper.removePrefix("asset:")).use { BitmapFactory.decodeStream(it) }
        }.getOrNull() else null
    }
    if (bmp != null) {
        Box(Modifier.fillMaxSize()) {
            Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            Box(Modifier.fillMaxSize().background(Color.Black.copy(cfg.darken)))
        }
    } else {
        val cols = remember(cfg.wallpaper) {
            if (cfg.wallpaper.isBlank()) listOf(Color(0xFF6D28D9), Color(0xFF9333EA), Color(0xFF1E1B4B))
            else cfg.wallpaper.split(",").mapNotNull { runCatching { Color(android.graphics.Color.parseColor(it)) }.getOrNull() }.ifEmpty { listOf(Color(0xFF6D28D9), Color(0xFF1E1B4B)) }
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(cols)).background(Color.Black.copy(cfg.darken)))
    }
}

@Composable
fun WidgetsRow() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f).aspectRatio(1.04f).background(Color(0xFF8E9AAF).copy(0.84f), RoundedCornerShape(28.dp)).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Budapest", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("☁", color = Color.White)
            }
            Text("6°", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(4.dp))
            Text("Precipitation\n3,4 mm today", color = Color.White, fontSize = 10.sp)
            Text("Wind\n11 km/h", color = Color.White, fontSize = 10.sp)
        }
        Box(Modifier.weight(1f).aspectRatio(1.04f).background(Color(0xFF111114), RoundedCornerShape(28.dp)).padding(12.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.fillMaxSize().background(Color.White, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                Text("11:19", color = Color.Black, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun IosIcon(app: AppItem, cfg: Cfg, onClick: () -> Unit) {
    val ctx = LocalContext.current
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        if (pressed) 0.90f else 1f,
        spring(0.65f, (2200f * 180f / cfg.openMs.coerceAtLeast(60))), label = "s"
    )
    val bmp = remember(app.pkg, cfg.darkIcons) {
        val folder = if (cfg.darkIcons) "icons_dark" else "icons_light"
        val pre = if (cfg.darkIcons) "icon_dark_" else "icon_light_"
        val name = pre + String.format("%03d", kotlin.math.abs(app.pkg.hashCode()) % 220) + ".png"
        runCatching { ctx.assets.open("$folder/$name").use { BitmapFactory.decodeStream(it) } }
            .getOrNull() ?: runCatching { app.icon.toBitmap(128, 128) }.getOrNull()
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 4.dp).graphicsLayer { scaleX = scale; scaleY = scale }.clickable {
        pressed = true; onClick(); pressed = false
    }) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(percent = 38)).background(if (cfg.darkIcons) Color(0xFF1C1C1E) else Color.White.copy(0.18f)), contentAlignment = Alignment.Center) {
            if (bmp != null) Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize().padding(2.dp), contentScale = ContentScale.Crop)
            else Text("◎", color = Color.White)
            if (cfg.hlOn) {
                val rad = Math.toRadians(cfg.hlAngle.toDouble())
                val dx = kotlin.math.cos(rad).toFloat()
                val dy = kotlin.math.sin(rad).toFloat()
                Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color.White.copy(0.42f), Color.Transparent, Color.Black.copy(0.12f)), Offset(if (dx >= 0) 0f else 1000f, if (dy >= 0) 0f else 1000f), Offset(if (dx >= 0) 1000f else 0f, if (dy >= 0) 1000f else 0f))))
            }
        }
        Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun DrawerScreen(cfg: Cfg, apps: List<AppItem>, onOpen: (AppItem) -> Unit, onSettings: () -> Unit, onHome: () -> Unit) {
    var q by remember { mutableStateOf("") }
    val list = remember(q, apps) { if (q.isBlank()) apps else apps.filter { it.label.contains(q, true) } }
    Column(Modifier.fillMaxSize().background(Color(0xFF1B1230)).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("← Home", color = Color.White, modifier = Modifier.clickable { onHome() })
            Text("⚙ Настройки", color = Color.White, modifier = Modifier.clickable { onSettings() })
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth().background(Color.White.copy(0.12f), RoundedCornerShape(20.dp)).padding(10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            list.take(4).forEach { IosIcon(it, cfg) { onOpen(it) } }
        }
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(GridCells.Fixed(4), Modifier.weight(1f)) {
            items(list) { app -> IosIcon(app, cfg) { onOpen(app) } }
        }
        TextField(q, { q = it }, Modifier.fillMaxWidth(), placeholder = { Text("search") })
    }
}

@Composable
fun LockScreen(cfg: Cfg, onUnlock: () -> Unit) {
    var drag by remember { mutableFloatStateOf(0f) }
    val unlocked = drag > 220f
    val y by animateFloatAsState(if (unlocked) -1800f else 0f, spring(0.82f, (1200f * 340f / cfg.lockMs.coerceAtLeast(80))), label = "l")
    if (unlocked) LaunchedEffect(Unit) { onUnlock() }
    Box(Modifier.fillMaxSize().background(Color(0xFF0F172A)).graphicsLayer { translationY = y }.pointerInput(Unit) { detectVerticalDragGestures { _, d -> drag += d } }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("2:32", color = Color.White, fontSize = 74.sp)
            Text("Swipe up to unlock", color = Color.White.copy(0.65f))
        }
    }
}

@Composable
fun ControlCenter(onClose: () -> Unit) {
    var b by remember { mutableFloatStateOf(0.7f) }
    var v by remember { mutableFloatStateOf(0.5f) }
    Box(Modifier.fillMaxSize().background(Color(0xFF0F172A)).clickable { onClose() }) {
        Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Control Center", color = Color.White, fontSize = 22.sp)
            GlassBox { Column(Modifier.padding(14.dp)) { Text("Brightness", color = Color.White); Slider(b, { b = it }) } }
            GlassBox { Column(Modifier.padding(14.dp)) { Text("Volume", color = Color.White); Slider(v, { v = it }) } }
            Text("Tap anywhere to close", color = Color.White.copy(0.6f))
        }
    }
}

@Composable
fun GlassBox(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Color.White.copy(0.12f)).border(0.7.dp, Color.White.copy(0.35f), RoundedCornerShape(24.dp))) { content() }
}

@Composable
fun SettingsHome(onBack: () -> Unit, go: (Screen) -> Unit) {
    val items = listOf(
        "Animation Lab" to Screen.ANIM_LAB, "App Animation" to Screen.APP_ANIM,
        "Dock customization" to Screen.DOCK, "Search Bar Position" to Screen.SEARCH,
        "Icon highlights" to Screen.HIGHLIGHTS, "Swipe actions" to Screen.SWIPE, "Wallpaper Studio" to Screen.WALLPAPER
    )
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("VoidIOS Settings", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(12.dp))
        items.forEach { (t, s) -> Text(t, color = Color.White, fontSize = 18.sp, modifier = Modifier.fillMaxWidth().clickable { go(s) }.padding(vertical = 14.dp)) }
    }
}

@Composable
fun AnimLab(cfg: Cfg, save: (Cfg) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("Animation lab", color = Color.White, fontSize = 24.sp)
        Text("Open duration · ${cfg.openMs} ms", color = Color.White)
        Slider(cfg.openMs.toFloat(), { save(cfg.copy(openMs = it.toInt())) }, valueRange = 120f..800f)
        Text("Close duration · ${cfg.closeMs} ms", color = Color.White)
        Slider(cfg.closeMs.toFloat(), { save(cfg.copy(closeMs = it.toInt())) }, valueRange = 120f..800f)
        Text("Lockscreen duration · ${cfg.lockMs} ms", color = Color.White)
        Slider(cfg.lockMs.toFloat(), { save(cfg.copy(lockMs = it.toInt())) }, valueRange = 120f..800f)
        Text("Damping · ${"%.2f".format(cfg.damping)}", color = Color.White)
        Slider(cfg.damping, { save(cfg.copy(damping = it)) }, valueRange = 0.5f..1.2f)
    }
}

@Composable
fun AppAnimScreen(cfg: Cfg, save: (Cfg) -> Unit, onLab: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ App Animation", color = Color.White)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable Animation", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.appAnim, { save(cfg.copy(appAnim = it)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Advanced Texture", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.advTexture, { save(cfg.copy(advTexture = it)) })
        }
        Text("Zoom out · ${cfg.zoomOut.toInt()}%", color = Color.White)
        Slider(cfg.zoomOut, { save(cfg.copy(zoomOut = it)) }, valueRange = 0f..25f)
        Text("Animation Lab ›", color = Color.White, modifier = Modifier.clickable { onLab() }.padding(vertical = 12.dp))
    }
}

@Composable
fun DockScreen(cfg: Cfg, save: (Cfg) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Show dock background", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.dockBg, { save(cfg.copy(dockBg = it)) })
        }
        Text("Dock corner radius · ${cfg.dockRadius.toInt()}%", color = Color.White)
        Slider(cfg.dockRadius, { save(cfg.copy(dockRadius = it)) }, valueRange = 20f..50f)
        Text("Dock vertical offset · ${cfg.dockY.toInt()} dp", color = Color.White)
        Slider(cfg.dockY, { save(cfg.copy(dockY = it)) }, valueRange = -40f..40f)
    }
}

@Composable
fun SearchScreen(cfg: Cfg, save: (Cfg) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("VERTICAL OFFSET · ${cfg.searchY.toInt()} px", color = Color.White)
        Slider(cfg.searchY, { save(cfg.copy(searchY = it)) }, valueRange = -60f..60f)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Hide search capsule", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.hideSearch, { save(cfg.copy(hideSearch = it)) })
        }
    }
}

@Composable
fun HighlightsScreen(cfg: Cfg, save: (Cfg) -> Unit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("Icon highlights", color = Color.White, fontSize = 24.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Enable Highlights", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.hlOn, { save(cfg.copy(hlOn = it)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark iOS 26 icons", color = Color.White, modifier = Modifier.weight(1f))
            Switch(cfg.darkIcons, { save(cfg.copy(darkIcons = it)) })
        }
        Text("Light angle · ${cfg.hlAngle.toInt()}°", color = Color.White)
        Slider(cfg.hlAngle, { save(cfg.copy(hlAngle = it)) }, valueRange = 0f..360f)
    }
}

@Composable
fun SwipeScreen(cfg: Cfg, save: (Cfg) -> Unit, onBack: () -> Unit) {
    val titles = listOf("Nothing", "Search", "System Notification Bar", "System Control Center", "Built-in Control Center", "Built-in Lockscreen")
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("Left Swipe Action", color = Color.White, fontSize = 20.sp)
        titles.forEachIndexed { i, t ->
            Row(Modifier.fillMaxWidth().clickable { save(cfg.copy(leftAction = i)) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(cfg.leftAction == i, null)
                Text(t, color = Color.White)
            }
        }
        Text("Right Swipe Action", color = Color.White, fontSize = 20.sp)
        titles.forEachIndexed { i, t ->
            Row(Modifier.fillMaxWidth().clickable { save(cfg.copy(rightAction = i)) }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(cfg.rightAction == i, null)
                Text(t, color = Color.White)
            }
        }
    }
}

@Composable
fun WallpaperScreen(cfg: Cfg, save: (Cfg) -> Unit, ctx: Context, onBack: () -> Unit) {
    val assets = remember { ctx.assets.list("wallpapers")?.sorted() ?: emptyList() }
    Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        Text("‹ Back", color = Color.White, modifier = Modifier.clickable { onBack() })
        Text("Wallpaper Studio · iOS 26", color = Color.White, fontSize = 22.sp)
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.weight(1f)) {
            items(assets) { f ->
                val bmp = remember(f) { runCatching { ctx.assets.open("wallpapers/$f").use { BitmapFactory.decodeStream(it) } }.getOrNull() }
                Box(Modifier.padding(4.dp).aspectRatio(0.56f).clip(RoundedCornerShape(14.dp)).clickable { save(cfg.copy(wallpaper = "asset:wallpapers/$f")) }) {
                    if (bmp != null) Image(bmp.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
        }
        Text("Darken · ${"%.2f".format(cfg.darken)}", color = Color.White)
        Slider(cfg.darken, { save(cfg.copy(darken = it)) }, valueRange = 0f..0.7f)
    }
}
"""
}

for p, c in files.items():
    d = os.path.dirname(p)
    if d:
        os.makedirs(d, exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        f.write(c.lstrip("\n"))

os.makedirs("app/src/main/assets/icons_light", exist_ok=True)
os.makedirs("app/src/main/assets/icons_dark", exist_ok=True)
os.makedirs("app/src/main/assets/wallpapers", exist_ok=True)

palette = [(94,139,255),(255,107,129),(255,159,67),(46,213,115),(155,89,182),(72,219,251),(84,160,255),(255,107,107)]

def icon(path, base, dark=False):
    s = 512
    bg = (28,28,30) if dark else tuple(max(0, int(c*0.85)) for c in base)
    im = Image.new("RGBA", (s, s), bg + (255,))
    mask = Image.new("L", (s, s), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0,0,s,s), radius=int(s*0.48), fill=255)
    out = Image.new("RGBA", (s, s), (0,0,0,0))
    out.paste(im, (0,0), mask)
    d = ImageDraw.Draw(out)
    g = int(s*0.3); c0 = s//2
    col = (255,255,255,235) if not dark else (180,190,255,235)
    d.rounded_rectangle((c0-g//2, c0-g//2, c0+g//2, c0+g//2), radius=g//4, outline=col, width=14)
    out.save(path, "PNG")

for i, col in enumerate(palette * 28):
    icon(f"app/src/main/assets/icons_light/icon_light_{i:03d}.png", col, False)
    icon(f"app/src/main/assets/icons_dark/icon_dark_{i:03d}.png", col, True)

for w in range(10):
    top = (random.randint(40,130), random.randint(40,120), random.randint(120,220))
    bot = (random.randint(5,40), random.randint(5,35), random.randint(25,90))
    img = Image.new("RGB", (1440, 3200))
    px = img.load()
    for y in range(3200):
        t = y / 3200.0
        r = int(top[0]*(1-t)+bot[0]*t)
        g = int(top[1]*(1-t)+bot[1]*t)
        b = int(top[2]*(1-t)+bot[2]*t)
        for x in range(1440):
            px[x, y] = (r, g, b)
    img = img.filter(ImageFilter.GaussianBlur(20))
    img.save(f"app/src/main/assets/wallpapers/ios26_wall_{w:02d}.webp", "WEBP", quality=88)
print("DONE")
