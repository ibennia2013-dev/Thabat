package com.sourcecore.thabat

import android.content.Context
import android.content.SharedPreferences

/**
 * Local-only persistence for the streak counter and the 21-day program checklist.
 *
 * Day boundary note: "day" is computed as System.currentTimeMillis() / DAY_MILLIS,
 * i.e. a UTC epoch-day index, not local midnight. That is simple and good enough
 * for a v0.1 habit counter, but it means the streak can roll over a few hours off
 * from the user's local midnight depending on time zone. If exact local-midnight
 * rollover matters, replace currentDayIndex() with a Calendar-based local-date
 * computation; that is a deliberate scope cut here, not an oversight.
 */
class StreakManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    sealed class MarkResult {
        data class Marked(val newStreak: Int) : MarkResult()
        data class AlreadyMarkedToday(val currentStreak: Int) : MarkResult()
    }

    fun currentStreak(): Int = prefs.getInt(KEY_STREAK_COUNT, 0)

    fun markTodayDone(): MarkResult {
        val today = currentDayIndex()
        val lastMarkedDay = prefs.getLong(KEY_LAST_MARK_DAY, Long.MIN_VALUE)

        if (lastMarkedDay == today) {
            return MarkResult.AlreadyMarkedToday(currentStreak())
        }

        val previousStreak = currentStreak()
        val newStreak = if (lastMarkedDay == today - 1) previousStreak + 1 else 1

        prefs.edit()
            .putInt(KEY_STREAK_COUNT, newStreak)
            .putLong(KEY_LAST_MARK_DAY, today)
            .apply()

        return MarkResult.Marked(newStreak)
    }

    fun resetStreak() {
        prefs.edit()
            .putInt(KEY_STREAK_COUNT, 0)
            .putLong(KEY_LAST_MARK_DAY, Long.MIN_VALUE)
            .apply()
    }

    fun isProgramDayDone(dayIndex: Int): Boolean =
        prefs.getBoolean(KEY_DAY_DONE_PREFIX + dayIndex, false)

    fun setProgramDayDone(dayIndex: Int, done: Boolean) {
        prefs.edit().putBoolean(KEY_DAY_DONE_PREFIX + dayIndex, done).apply()
    }

    companion object {
        private const val PREFS_NAME = "thabat_prefs"
        private const val KEY_STREAK_COUNT = "streak_count"
        private const val KEY_LAST_MARK_DAY = "last_mark_day"
        private const val KEY_DAY_DONE_PREFIX = "program_day_done_"
        private const val DAY_MILLIS = 86_400_000L

        fun currentDayIndex(): Long = System.currentTimeMillis() / DAY_MILLIS
    }
}
