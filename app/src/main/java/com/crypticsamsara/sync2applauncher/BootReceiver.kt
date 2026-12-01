package com.crypticsamsara.sync2applauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON" ||
            action == "com.htc.intent.action.QUICKBOOT_POWERON") {

            val prefs = context.getSharedPreferences("BoxLauncherPrefs", Context.MODE_PRIVATE)
            val targetPackage = prefs.getString("autostart_package", null) ?: return
            val delayMs = prefs.getLong("autostart_delay_ms", 3000L)

            // Record boot timestamp so MainActivity knows startup boot already ran
            prefs.edit().putLong("last_boot_handled", SystemClock.elapsedRealtime()).apply()

            val pendingResult = goAsync()

            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(targetPackage)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                    }
                } finally {
                    pendingResult.finish()
                }
            }, delayMs)
        }
    }
}
