package com.crypticsamsara.sync2applauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.graphics.drawable.Drawable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppItem(
    val packageName: String,
    val appName: String,
    val icon: Drawable?,
    val intent: Intent?,
    val isSystemApp: Boolean
)

class AppRepository(private val context: Context) {
    suspend fun getInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)

        resolveInfos.mapNotNull { resolveInfo ->
            try {
                val activityInfo = resolveInfo.activityInfo
                val packageName = activityInfo.packageName
                val appName = resolveInfo.loadLabel(pm).toString()
                val icon = resolveInfo.loadIcon(pm)
                val launchIntent = pm.getLaunchIntentForPackage(packageName)
                val isSystem = (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                if (launchIntent != null) {
                    AppItem(
                        packageName = packageName,
                        appName = appName,
                        icon = icon,
                        intent = launchIntent,
                        isSystemApp = isSystem
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                null
            }
        }.sortedBy { it.appName.lowercase() }
    }
}
