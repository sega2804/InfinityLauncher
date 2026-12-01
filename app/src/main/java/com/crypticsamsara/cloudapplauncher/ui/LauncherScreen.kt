package com.crypticsamsara.cloudapplauncher.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crypticsamsara.cloudapplauncher.R
import com.crypticsamsara.cloudapplauncher.data.AppItem
import com.crypticsamsara.cloudapplauncher.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class LauncherTab {
    Home, AllApps, Settings
}

@Composable
fun LauncherScreen(viewModel: LauncherViewModel) {
    var selectedTab by remember { mutableStateOf(LauncherTab.Home) }
    val apps by viewModel.filteredApps.collectAsState()
    val allAppsRaw by viewModel.apps.collectAsState()
    val favoriteApps by viewModel.favoriteApps.collectAsState()
    val favoritePackages by viewModel.favoritePackages.collectAsState()
    val spotlightApp by viewModel.spotlightApp.collectAsState()
    val autoStartPackage by viewModel.autoStartPackage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val context = LocalContext.current

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    var selectedAppForDialog by remember { mutableStateOf<AppItem?>(null) }

    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val now = Date()
            currentTime = SimpleDateFormat("h:mm a", Locale.getDefault()).format(now)
            currentDate = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now)
            kotlinx.coroutines.delay(1000)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xF21B1917),
                modifier = Modifier.width(280.dp)
            ) {
                CloudDrawerContent(
                    selectedTab = selectedTab,
                    onTabSelected = {
                        selectedTab = it
                        coroutineScope.launch { drawerState.close() }
                    },
                    currentTime = currentTime,
                    currentDate = currentDate
                )
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Sky & Cloud Wallpaper Background
            Image(
                painter = painterResource(id = R.drawable.cloud_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Scrim Overlay for contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x55000000),
                                Color(0x88000000)
                            )
                        )
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                // Left Navigation Rail
                CloudNavigationRail(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                )

                // Divider line
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color(0x33FFFFFF))
                )

                // Main Content Pane
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(28.dp)
                ) {
                    Crossfade(targetState = selectedTab, label = "tabCrossfade") { tab ->
                        when (tab) {
                            LauncherTab.Home -> HomeView(
                                apps = allAppsRaw,
                                favoriteApps = favoriteApps,
                                spotlightApp = spotlightApp,
                                autoStartPackage = autoStartPackage,
                                currentTime = currentTime,
                                currentDate = currentDate,
                                onAppClick = { viewModel.launchApp(it, context) },
                                onAppLongClick = { selectedAppForDialog = it },
                                onNavigateToAllApps = { selectedTab = LauncherTab.AllApps },
                                onNavigateToSettings = { selectedTab = LauncherTab.Settings },
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                            )
                            LauncherTab.AllApps -> AllAppsView(
                                apps = apps,
                                autoStartPackage = autoStartPackage,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onAppClick = { viewModel.launchApp(it, context) },
                                onAppLongClick = { selectedAppForDialog = it },
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                            )
                            LauncherTab.Settings -> QuickSettingsView(
                                apps = allAppsRaw,
                                favoritePackages = favoritePackages,
                                spotlightPackage = viewModel.spotlightPackage.collectAsState().value,
                                autoStartPackage = autoStartPackage,
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onSetSpotlightApp = { viewModel.setSpotlightApp(it) },
                                onSelectAutoStartApp = { viewModel.setAutoStartApp(it) },
                                onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                            )
                        }
                    }

                    // Auto-Boot Configuration Dialog
                    if (selectedAppForDialog != null) {
                        val app = selectedAppForDialog!!
                        val isCurrentAuto = app.packageName == autoStartPackage
                        val isFav = favoritePackages.contains(app.packageName)
                        AlertDialog(
                            onDismissRequest = { selectedAppForDialog = null },
                            containerColor = Color(0xFA2B2824),
                            titleContentColor = CloudCream,
                            textContentColor = CloudTextWhite,
                            title = { Text("Configure ${app.appName}") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text("Package: ${app.packageName}")
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel.toggleFavorite(app.packageName)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isFav) CloudTerracotta else Color(0xFF3B3733)
                                            )
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (isFav) "Favorite" else "Mark Favorite")
                                        }

                                        Button(
                                            onClick = {
                                                viewModel.setSpotlightApp(app.packageName)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3733))
                                        ) {
                                            Text("Spotlight")
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        viewModel.setAutoStartApp(if (isCurrentAuto) null else app.packageName)
                                        selectedAppForDialog = null
                                    }
                                ) {
                                    Text(if (isCurrentAuto) "Clear Auto-Boot" else "Set as Auto-Boot", color = CloudTerracotta)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { selectedAppForDialog = null }) {
                                    Text("Close", color = CloudTextMuted)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CloudNavigationRail(
    selectedTab: LauncherTab,
    onTabSelected: (LauncherTab) -> Unit,
    onOpenDrawer: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(200.dp)
            .fillMaxHeight()
            .background(Color(0x99171614))
            .padding(vertical = 28.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Brand Logo Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenDrawer() }
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(CloudTerracotta, Color(0xFF3B3733))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cloud,
                        contentDescription = "Cloud",
                        tint = CloudCream,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = "Cloud",
                        color = CloudCream,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Launcher",
                        color = CloudTerracotta,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Navigation Items
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavRailItem(
                    label = "Home",
                    icon = Icons.Default.Home,
                    isSelected = selectedTab == LauncherTab.Home,
                    onClick = { onTabSelected(LauncherTab.Home) }
                )
                NavRailItem(
                    label = "All Apps",
                    icon = Icons.Default.Apps,
                    isSelected = selectedTab == LauncherTab.AllApps,
                    onClick = { onTabSelected(LauncherTab.AllApps) }
                )
                NavRailItem(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    isSelected = selectedTab == LauncherTab.Settings,
                    onClick = { onTabSelected(LauncherTab.Settings) }
                )
            }
        }
    }
}

@Composable
fun CloudDrawerContent(
    selectedTab: LauncherTab,
    onTabSelected: (LauncherTab) -> Unit,
    currentTime: String,
    currentDate: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cloud,
                    contentDescription = "Cloud",
                    tint = CloudCream,
                    modifier = Modifier.size(32.dp)
                )
                Text("Cloud Menu", color = CloudCream, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }

            Divider(color = Color(0x33FFFFFF))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NavigationDrawerItem(
                    label = { Text("Home", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.Home,
                    onClick = { onTabSelected(LauncherTab.Home) },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
                NavigationDrawerItem(
                    label = { Text("All Apps", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.AllApps,
                    onClick = { onTabSelected(LauncherTab.AllApps) },
                    icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
                NavigationDrawerItem(
                    label = { Text("Quick Settings", fontSize = 16.sp) },
                    selected = selectedTab == LauncherTab.Settings,
                    onClick = { onTabSelected(LauncherTab.Settings) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = CloudTerracotta,
                        selectedTextColor = Color.White
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0x33FFFFFF))
                .padding(16.dp)
        ) {
            Text(currentTime, color = CloudCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(currentDate, color = CloudTextMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun NavRailItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isSelected || isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.04f else 1.0f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .focusable(),
        shape = RoundedCornerShape(12.dp),
        color = when {
            isSelected -> CloudTerracotta
            active -> Color(0x33FFFFFF)
            else -> Color.Transparent
        },
        border = if (isFocused) BorderStroke(1.dp, CloudCream) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else CloudTextWhite,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                color = if (isSelected) Color.White else CloudTextWhite,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun HomeView(
    apps: List<AppItem>,
    favoriteApps: List<AppItem>,
    spotlightApp: AppItem?,
    autoStartPackage: String?,
    currentTime: String,
    currentDate: String,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onNavigateToAllApps: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = currentDate,
                    color = CloudCream,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = currentTime,
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Top-Right Quick Status Buttons + Menu Drawer Button
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                QuickIconButton(icon = Icons.Default.Wifi) {}
                QuickIconButton(icon = Icons.Default.Notifications) {}
                QuickIconButton(icon = Icons.Default.Person) {}
            }
        }

        // Middle Section: "Your apps" Horizontal Row
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Your apps",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(favoriteApps, key = { it.packageName }) { app ->
                    AppCardSquircle(
                        appItem = app,
                        isAutoStart = app.packageName == autoStartPackage,
                        onCLick = { onAppClick(app) },
                        onLongClick = { onAppLongClick(app) }
                    )
                }

                item {
                    // All Apps Card at end of shelf
                    AllAppsCard(onClick = onNavigateToAllApps)
                }
            }
        }

        // Bottom Action Bar Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ActionButtonPill(label = "Search", icon = Icons.Default.Search, onClick = onNavigateToAllApps)
                ActionButtonPill(label = "Inputs", icon = Icons.Default.Tv, onClick = {})
                ActionButtonPill(label = "Settings", icon = Icons.Default.Settings, onClick = onNavigateToSettings)
            }
        }
    }
}

@Composable
fun AppCardSquircle(
    appItem: AppItem,
    isAutoStart: Boolean,
    onCLick: () -> Unit,
    onLongClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.15f else 1.0f, label = "scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.scale(scale)
    ) {
        Surface(
            modifier = Modifier
                .size(130.dp, 130.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                                androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                            }
                        }
                    }
                }
                .focusable()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onCLick() },
                        onLongPress = { onLongClick() }
                    )
                },
            shape = RoundedCornerShape(32.dp),
            color = if (active) Color(0xFFFFF8F2) else Color(0xCCF7E1D3),
            border = if (active) BorderStroke(3.dp, CloudTerracotta) else null,
            shadowElevation = if (active) 16.dp else 4.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(CloudTerracotta),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = appItem.icon,
                        contentDescription = appItem.appName,
                        modifier = Modifier.size(46.dp)
                    )
                }

                if (isAutoStart) {
                    Badge(
                        containerColor = CloudTerracotta,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Auto",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = appItem.appName,
            color = if (active) Color.White else CloudCream,
            fontSize = 15.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun AllAppsCard(onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.15f else 1.0f, label = "scale")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.scale(scale)
    ) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .size(130.dp, 130.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                                androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                            }
                        }
                    }
                }
                .focusable(),
            shape = RoundedCornerShape(32.dp),
            color = if (active) Color(0xFFFFF8F2) else Color(0xCCF7E1D3),
            border = if (active) BorderStroke(3.dp, CloudTerracotta) else null,
            shadowElevation = if (active) 16.dp else 4.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(CloudTerracotta),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = "All Apps",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "All apps",
            color = if (active) Color.White else CloudCream,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun QuickIconButton(icon: ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(Color(0x66FFFFFF))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun ActionButtonPill(label: String, icon: ImageVector, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(targetValue = if (isFocused) 1.08f else 1.0f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = Modifier
            .height(48.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(),
        shape = RoundedCornerShape(24.dp),
        color = CloudTerracotta,
        border = if (isFocused) BorderStroke(2.dp, Color.White) else null,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Text(label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AllAppsView(
    apps: List<AppItem>,
    autoStartPackage: String?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                Text(
                    text = "All Applications (${apps.size})",
                    color = CloudCream,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search apps...", color = CloudTextMuted) },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CloudTextMuted)
                },
                modifier = Modifier
                    .width(300.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CloudTerracotta,
                    unfocusedBorderColor = Color(0xFF3B3733),
                    focusedContainerColor = Color(0x9922201D),
                    unfocusedContainerColor = Color(0x661C1A18),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        coroutineScope.launch {
                            gridState.scrollBy(-dragAmount)
                        }
                    }
                },
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(apps, key = { it.packageName }) { app ->
                AppCard(
                    appItem = app,
                    isAutoStart = app.packageName == autoStartPackage,
                    onCLick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) }
                )
            }
        }
    }
}

@Composable
fun QuickSettingsView(
    apps: List<AppItem>,
    favoritePackages: Set<String>,
    spotlightPackage: String?,
    autoStartPackage: String?,
    onToggleFavorite: (String) -> Unit,
    onSetSpotlightApp: (String?) -> Unit,
    onSelectAutoStartApp: (String?) -> Unit,
    onOpenDrawer: () -> Unit
) {
    val context = LocalContext.current
    var isOverlayGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(context) else true
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickIconButton(icon = Icons.Default.Menu, onClick = onOpenDrawer)
                Text(
                    text = "Settings & Favorites Manager",
                    color = CloudCream,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Favorite Apps Customizer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC262422)),
                border = BorderStroke(1.dp, Color(0xFF3B3733))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Customize 'Your Apps' Favorites Row",
                        color = CloudCream,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Toggle the star on any application to feature it in the main home screen row.",
                        color = CloudTextMuted,
                        fontSize = 14.sp
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        apps.take(12).forEach { app ->
                            val isFav = favoritePackages.contains(app.packageName)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x33FFFFFF))
                                    .clickable { onToggleFavorite(app.packageName) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = app.icon,
                                        contentDescription = app.appName,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(app.appName, color = Color.White, fontSize = 16.sp)
                                }
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = if (isFav) CloudTerracotta else CloudTextMuted,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Startup Auto-Boot Selector Manager
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC262422)),
                border = BorderStroke(1.dp, Color(0xFF3B3733))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Startup Auto-Boot App Selection",
                        color = CloudCream,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select which application should automatically launch when your Android box boots up.",
                        color = CloudTextMuted,
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val currentAuto = apps.find { it.packageName == autoStartPackage }
                        Text(
                            text = if (currentAuto != null) "Current: ${currentAuto.appName}" else "Current: None",
                            color = CloudTerracotta,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (autoStartPackage != null) {
                            Button(
                                onClick = { onSelectAutoStartApp(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3733))
                            ) {
                                Text("Clear Selection", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Overlay Permission Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC262422)),
                border = BorderStroke(1.dp, Color(0xFF3B3733))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Display Over Other Apps Permission",
                            color = CloudCream,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Required on Android 10+ for background boot receivers to launch target apps.",
                            color = CloudTextMuted,
                            fontSize = 14.sp
                        )
                    }
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOverlayGranted) Color(0xFF3B3733) else CloudTerracotta
                        )
                    ) {
                        Text(if (isOverlayGranted) "Granted ✓" else "Grant Permission", color = Color.White)
                    }
                }
            }
        }

        // Default Home Launcher Manager
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xCC262422)),
                border = BorderStroke(1.dp, Color(0xFF3B3733))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Set Default Home App",
                            color = CloudCream,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Open system default home app settings to set Cloud Launcher as your permanent launcher.",
                            color = CloudTextMuted,
                            fontSize = 14.sp
                        )
                    }
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Settings.ACTION_HOME_SETTINGS)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val intent = Intent(Settings.ACTION_SETTINGS)
                                context.startActivity(intent)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CloudTerracotta)
                    ) {
                        Text("Open Settings", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AppCard(
    appItem: AppItem,
    isAutoStart: Boolean,
    onCLick: () -> Unit,
    onLongClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.08f else 1.0f, label = "scale")

    Card(
        modifier = Modifier
            .size(160.dp, 180.dp)
            .scale(scale)
            .onFocusChanged { isFocused = it.isFocused }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            androidx.compose.ui.input.pointer.PointerEventType.Enter -> isHovered = true
                            androidx.compose.ui.input.pointer.PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onCLick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(20.dp),
        border = if (active) BorderStroke(2.dp, CloudTerracotta) else BorderStroke(1.dp, Color(0x33FFFFFF)),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0xEE262422) else Color(0xCC262422)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (active) 12.dp else 4.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AsyncImage(
                    model = appItem.icon,
                    contentDescription = appItem.appName,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = appItem.appName,
                    color = CloudTextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clickable { onLongClick() }
            ) {
                Badge(
                    containerColor = if (isAutoStart) CloudTerracotta else Color(0xFF423E38)
                ) {
                    Icon(
                        imageVector = if (isAutoStart) Icons.Default.FlashOn else Icons.Default.Settings,
                        contentDescription = "Config",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
