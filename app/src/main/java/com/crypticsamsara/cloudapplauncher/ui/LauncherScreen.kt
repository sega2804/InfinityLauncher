package com.crypticsamsara.cloudapplauncher.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.crypticsamsara.cloudapplauncher.data.AppItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun LauncherScreen(viewModel: LauncherViewModel) {
    val apps by viewModel.filteredApps.collectAsState()
    val autoStartPackage by viewModel.autoStartPackage.collectAsState()
    val context = LocalContext.current
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    var selectedAppForDialog by remember { mutableStateOf<AppItem?>(null) }

    var currentTime by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1C23), Color(0xFF0F1115))
                )
            )
            .padding(32.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Shelf / Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CloudApp AOSP Launcher",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    val autoStartAppName = apps.find { it.packageName == autoStartPackage }?.appName
                    Text(
                        text = if (autoStartAppName != null) "Auto-Boot App: $autoStartAppName" else "No Auto-Boot App Configured (Long press app to set)",
                        color = Color.LightGray,
                        fontSize = 16.sp
                    )
                }

                Text(
                    text = currentTime,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            // Featured / Spotlight Banner (Top Shelf)
            if (apps.isNotEmpty()) {
                val featuredApp = apps.first()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2A2D3A))
                        .padding(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        AsyncImage(
                            model = featuredApp.icon,
                            contentDescription = featuredApp.appName,
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                Text("FEATURED APP", color = Color.White, modifier = Modifier.padding(4.dp))
                            }
                            Text(
                                text = featuredApp.appName,
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Package: ${featuredApp.packageName}",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "All Applications (${apps.size}) - [Long-press or click to configure Auto-Boot]",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // App Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                state = gridState,
                modifier = Modifier
                    .fillMaxWidth()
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
                        onCLick = {
                            viewModel.launchApp(app, context)
                        },
                        onLongClick = {
                            selectedAppForDialog = app
                        }
                    )
                }
            }
        }

        // Configuration Dialog
        if (selectedAppForDialog != null) {
            val app = selectedAppForDialog!!
            val isCurrentAuto = app.packageName == autoStartPackage
            AlertDialog(
                onDismissRequest = { selectedAppForDialog = null },
                title = { Text("Configure ${app.appName}") },
                text = { Text(if (isCurrentAuto) "Remove this app from startup auto-boot?" else "Set this app as the Startup Auto-Boot app?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.setAutoStartApp(if (isCurrentAuto) null else app.packageName)
                            selectedAppForDialog = null
                        }
                    ) {
                        Text(if (isCurrentAuto) "Clear Auto-Boot" else "Set as Auto-Boot")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedAppForDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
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
    val scale by animateFloatAsState(targetValue = if (active) 1.1f else 1.0f, label = "scale")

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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (active) Color(0xFF3B4252) else Color(0xFF222630)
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
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = appItem.appName,
                    color = Color.White,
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
                    containerColor = if (isAutoStart) MaterialTheme.colorScheme.primary else Color(0xFF4C566A)
                ) {
                    Text(
                        text = if (isAutoStart) "★ AUTO" else "⚙ SET",
                        color = Color.White,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}
