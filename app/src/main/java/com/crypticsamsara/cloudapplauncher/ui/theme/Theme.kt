package com.crypticsamsara.cloudapplauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CloudColorScheme = darkColorScheme(
    primary = CloudTerracotta,
    onPrimary = CloudTextWhite,
    secondary = CloudCream,
    onSecondary = CloudWarmDarkBg,
    tertiary = CloudTerracotta,
    background = CloudWarmDarkBg,
    onBackground = CloudTextWhite,
    surface = CloudCardBg,
    onSurface = CloudTextWhite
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
