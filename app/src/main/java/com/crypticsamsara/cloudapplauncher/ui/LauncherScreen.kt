package com.crypticsamsara.cloudapplauncher.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
    var isMenuExpanded by remember { mutableStateOf(true) }
    val apps by viewModel.filteredApps.collectAsState()
    val allAppsRaw by viewModel.apps.collectAsState()
    val favoriteApps by viewModel.favoriteApps.collectAsState()
    val favoritePackages by viewModel.favoritePackages.collectAsState()
    val spotlightApp by viewModel.spotlightApp.collectAsState()
    val spotlightPackage by viewModel.spotlightPackage.collectAsState()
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
                    onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                    isMenuExpanded = isMenuExpanded,
                    onToggleMenu = { isMenuExpanded = !isMenuExpanded }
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
                                favoritePackages = favoritePackages,
                                spotlightPackage = spotlightPackage,
                                autoStartPackage = autoStartPackage,
                                currentTime = currentTime,
                                currentDate = currentDate,
                                onAppClick = { viewModel.launchApp(it, context) },
                                onAppLongClick = { selectedAppForDialog = it },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onSetSpotlightApp = { viewModel.setSpotlightApp(it) },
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
    onOpenDrawer: () -> Unit,
    isMenuExpanded: Boolean,
    onToggleMenu: () -> Unit
) {
    val railWidth by animateDpAsState(
        targetValue = if (isMenuExpanded) 220.dp else 80.dp,
        label = "railWidth"
    )

    Column(
        modifier = Modifier
            .width(railWidth)
            .fillMaxHeight()
            .background(Color(0x99171614))
            .padding(vertical = 28.dp, horizontal = if (isMenuExpanded) 12.dp else 16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Brand Logo Header & Toggle Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleMenu() }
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
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = CloudCream,
                        modifier = Modifier.size(24.dp)
                    )
                }
                if (isMenuExpanded) {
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
            }

            // Navigation Items
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NavRailItem(
                    label = "Home",
                    icon = Icons.Default.Home,
                    isSelected = selectedTab == LauncherTab.Home,
                    isExpanded = isMenuExpanded,
                    onClick = { onTabSelected(LauncherTab.Home) }
                )
                NavRailItem(
                    label = "All Apps",
                    icon = Icons.Default.Apps,
                    isSelected = selectedTab == LauncherTab.AllApps,
                    isExpanded = isMenuExpanded,
                    onClick = { onTabSelected(LauncherTab.AllApps) }
                )
                NavRailItem(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    isSelected = selectedTab == LauncherTab.Settings,
                    isExpanded = isMenuExpanded,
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
    isExpanded: Boolean,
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
                .padding(horizontal = if (isExpanded) 14.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isExpanded) Arrangement.spacedBy(12.dp) else Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else CloudTextWhite,
                modifier = Modifier.size(22.dp)
            )
            if (isExpanded) {
                Text(
                    text = label,
                    color = if (isSelected) Color.White else CloudTextWhite,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun HomeView(
    apps: List<AppItem>,
    favoriteApps: List<AppItem>,
    spotlightApp: AppItem?,
    favoritePackages: Set<String>,
    spotlightPackage: String?,
    autoStartPackage: String?,
    currentTime: String,
    currentDate: String,
    onAppClick: (AppItem) -> Unit,
    onAppLongClick: (AppItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSetSpotlightApp: (String?) -> Unit,
    onNavigateToAllApps: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val displayApps = if (favoriteApps.isNotEmpty()) favoriteApps else apps.take(8)
    val heroApp = spotlightApp ?: displayApps.firstOrNull() ?: apps.firstOrNull()
    val gridApps = displayApps.filter { it.packageName != heroApp?.packageName }.take(6)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header Row with Menu Drawer Button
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
                        text = "cloudappOS",
                        color = CloudCream,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = currentTime,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Split Bento Layout: Left Spotlight Hero + Right Bento Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Spotlight Hero Card
                if (heroApp != null) {
                    SpotlightHeroCard(
                        appItem = heroApp,
                        onClick = { onAppClick(heroApp) },
                        onLongClick = { onAppLongClick(heroApp) },
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight(0.92f)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight(0.92f)
                            .clip(RoundedCornerShape(40.dp))
                            .background(Color(0x38FFF6EA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No Apps Available", color = CloudCream, fontSize = 18.sp)
                    }
                }

                // Right Bento Tile Grid (2 columns x 3 rows)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(0.92f),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(gridApps, key = { it.packageName }) { app ->
                        BentoAppCard(
                            appItem = app,
                            isAutoStart = app.packageName == autoStartPackage,
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongClick(app) }
                        )
                    }
                }
            }

            // Bottom Action Bar Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    ActionButtonPill(label = "Search", icon = Icons.Default.Search, onClick = onNavigateToAllApps)
                    ActionButtonPill(label = "Edit Home", icon = Icons.Default.Settings, onClick = { showEditDialog = true })
                    ActionButtonPill(label = "Settings", icon = Icons.Default.Settings, onClick = onNavigateToSettings)
                }
            }
        }

        // Edit Home Customization Dialog
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                containerColor = Color(0xFA2B2824),
                titleContentColor = CloudCream,
                textContentColor = CloudTextWhite,
                title = { Text("Customize Home Screen") },
                text = {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text("Select Apps to show on Home:", color = CloudCream, fontWeight = FontWeight.Bold)
                        }
                        items(apps, key = { it.packageName }) { app ->
                            val isFav = favoritePackages.contains(app.packageName)
                            val isSpotlight = spotlightPackage == app.packageName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x33FFFFFF))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                                    Text(app.appName, color = Color.White, fontSize = 14.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onToggleFavorite(app.packageName) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (isFav) CloudTerracotta else Color(0xFF3B3733)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(if (isFav) "On Home" else "Add", fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onSetSpotlightApp(if (isSpotlight) null else app.packageName) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (isSpotlight) Color(0xFFE8641A) else Color(0xFF3B3733)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(if (isSpotlight) "Spotlight" else "Set Banner", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showEditDialog = false }) {
                        Text("Done", color = CloudTerracotta)
                    }
                }
            )
        }
    }
}

@Composable
fun SpotlightHeroCard(
    appItem: AppItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.03f else 1.0f, label = "scale")

    Card(
        modifier = modifier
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
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(40.dp),
        border = BorderStroke(3.dp, if (active) Color(0xFFFFD08A) else Color(0x99FFFFFF)),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF7943F)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (active) 32.dp else 16.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFB067), Color(0xFFE8641A), Color(0xFFC73F06))
                    )
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = appItem.icon,
                        contentDescription = appItem.appName,
                        modifier = Modifier.size(80.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = appItem.appName,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "cloudappplayer",
                    color = CloudCream,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun BentoAppCard(
    appItem: AppItem,
    isAutoStart: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    var isHovered by remember { mutableStateOf(false) }
    val active = isFocused || isHovered
    val scale by animateFloatAsState(targetValue = if (active) 1.05f else 1.0f, label = "scale")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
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
                    onTap = { onClick() },
                    onLongPress = { onLongClick() }
                )
            },
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(2.dp, if (active) Color(0xFFFFD08A) else Color(0x99FFFFFF)),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0x90FFFAF3) else Color(0x40FFF6EA)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (active) 20.dp else 8.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = appItem.icon,
                contentDescription = appItem.appName,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Text(
                text = appItem.appName,
                color = Color(0xFF3B1704),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )

            if (isAutoStart) {
                Badge(containerColor = CloudTerracotta) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Auto",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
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
            contentPadding = PaddingValues(top = 24.dp, bottom = 32.dp),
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
    val scale by animateFloatAsState(targetValue = if (active) 1.07f else 1.0f, label = "scale")

    Card(
        modifier = Modifier
            .size(140.dp, 140.dp)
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
        shape = RoundedCornerShape(36.dp),
        border = BorderStroke(2.dp, if (active) Color(0xFFFFD08A) else Color(0x99FFFFFF)),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0x70FFFAF3) else Color(0x38FFF6EA)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (active) 24.dp else 10.dp
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Bottom Cloud Bank with reduced opacity (75% / C2)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(Color(0xC2FFF6EA))
            )

            // Content: Prominent App Icon & Title
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(2.dp))
                AsyncImage(
                    model = appItem.icon,
                    contentDescription = appItem.appName,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Text(
                    text = appItem.appName,
                    color = Color(0xFF3B1704),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            // Auto-start badge indicator
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clickable { onLongClick() }
            ) {
                Badge(
                    containerColor = if (isAutoStart) CloudTerracotta else Color(0xAA3B1704)
                ) {
                    Icon(
                        imageVector = if (isAutoStart) Icons.Default.FlashOn else Icons.Default.Settings,
                        contentDescription = "Config",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}
