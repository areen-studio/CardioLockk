package com.cardiolock.app

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Keeps today's cardio time. Everything is stored locally in SharedPreferences. */
object Store {

    /** 60 minutes of cardio per day unlocks Instagram until midnight. */
    const val GOAL_MS: Long = 60L * 60L * 1000L

    val BLOCKED: Set<String> = setOf("com.instagram.android", "com.instagram.lite")

    private fun prefs(c: Context) =
        c.getSharedPreferences("cardiolock", Context.MODE_PRIVATE)

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** New day: start from zero again, and restart a running session from now. */
    private fun rollDay(c: Context) {
        val p = prefs(c)
        if (p.getString("day", null) != today()) {
            val running = p.getLong("start", 0L) > 0L
            p.edit()
                .putString("day", today())
                .putLong("doneMs", 0L)
                .putLong("start", if (running) System.currentTimeMillis() else 0L)
                .apply()
        }
    }

    fun isRunning(c: Context): Boolean {
        rollDay(c)
        return prefs(c).getLong("start", 0L) > 0L
    }

    /** Cardio time today in milliseconds, including a session that is running right now. */
    fun totalMs(c: Context): Long {
        rollDay(c)
        val p = prefs(c)
        val start = p.getLong("start", 0L)
        val running = if (start > 0L) (System.currentTimeMillis() - start).coerceAtLeast(0L) else 0L
        return p.getLong("doneMs", 0L) + running
    }

    fun isUnlocked(c: Context): Boolean = totalMs(c) >= GOAL_MS

    fun start(c: Context) {
        rollDay(c)
        if (!isRunning(c)) {
            prefs(c).edit().putLong("start", System.currentTimeMillis()).apply()
        }
    }

    fun stop(c: Context) {
        rollDay(c)
        val p = prefs(c)
        val start = p.getLong("start", 0L)
        if (start > 0L) {
            val added = (System.currentTimeMillis() - start).coerceAtLeast(0L)
            p.edit()
                .putLong("doneMs", p.getLong("doneMs", 0L) + added)
                .putLong("start", 0L)
                .apply()
        }
    }

    fun activity(c: Context): String =
        prefs(c).getString("activity", null) ?: Activities.all.first().name

    fun setActivity(c: Context, name: String) {
        prefs(c).edit().putString("activity", name).apply()
    }

    fun fmt(ms: Long): String {
        val s = (ms / 1000L).coerceAtLeast(0L)
        return String.format(Locale.US, "%02d:%02d", s / 60L, s % 60L)
    }
}
