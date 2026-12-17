package com.kidskeeper.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            if (Prefs.isLockActive(context)) {
                // Restart the foreground service so monitoring continues after reboot
                val serviceIntent = Intent(context, LockForegroundService::class.java)
                context.startForegroundService(serviceIntent)
            }
        }
    }
}
