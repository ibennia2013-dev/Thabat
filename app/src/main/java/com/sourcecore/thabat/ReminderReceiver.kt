package com.sourcecore.thabat

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            // A BroadcastReceiver cannot prompt for a runtime permission; if it was
            // never granted (or was revoked) we skip the notification instead of
            // crashing or silently pretending it was delivered.
            if (!granted) return
        }

        NotificationHelper.ensureChannel(context)
        val notification = NotificationHelper.buildDailyReminder(context).build()
        NotificationManagerCompat.from(context).notify(NotificationHelper.NOTIFICATION_ID, notification)
    }
}
