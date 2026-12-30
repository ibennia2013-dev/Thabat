package com.sourcecore.thabat

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

/**
 * Schedules a once-a-day reminder at REMINDER_HOUR local time.
 *
 * Uses AlarmManager.setInexactRepeating with INTERVAL_DAY. That deliberately avoids
 * SCHEDULE_EXACT_ALARM / setExactAndAllowWhileIdle: the trigger can drift by up to
 * roughly an hour depending on the device's doze/battery state, which is an
 * acceptable trade-off for a "remember to check in today" nudge and keeps the
 * manifest free of the exact-alarm permission. If a precise time matters later,
 * swap this for setExactAndAllowWhileIdle plus the SCHEDULE_EXACT_ALARM permission
 * and self-rescheduling from ReminderReceiver.
 */
object ReminderScheduler {

    private const val REMINDER_HOUR = 20
    private const val REQUEST_CODE = 2001

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    fun scheduleDaily(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent(context)
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent(context))
    }
}
