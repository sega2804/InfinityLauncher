package com.crypticsamsara.cloudapplauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CloudColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianBackground,
    secondary = NeonViolet,
    onSecondary = TextWhite,
    tertiary = NeonCyan,
    background = ObsidianBackground,
    onBackground = TextWhite,
    surface = ObsidianCardBg,
    onSurface = TextWhite
)

@Composable
fun CloudAppLauncherTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CloudColorScheme,
        typography = Typography,
        content = content
    )
}
