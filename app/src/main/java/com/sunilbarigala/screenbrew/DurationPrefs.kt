package com.sunilbarigala.screenbrew

import android.content.Context

// Where the user's chosen tile durations are stored (private to the app).
object DurationPrefs {
    private const val FILE = "brew"
    private const val KEY_MINUTES = "durations"
    private const val KEY_UNTIL_OFF = "until_off"

    val DEFAULTS = listOf(5, 15, 30, 60)
    const val MAX_MINUTES = 720     // 12 hours
    const val MAX_COUNT = 8

    private fun prefs(c: Context) =
        c.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The timed steps, sorted, 1..720 minutes, no duplicates. Never empty. */
    fun minutes(c: Context): List<Int> {
        val raw = prefs(c).getString(KEY_MINUTES, null) ?: return DEFAULTS
        val list = raw.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..MAX_MINUTES }
            .distinct()
            .sorted()
            .take(MAX_COUNT)
        return if (list.isEmpty()) DEFAULTS else list
    }

    fun untilOff(c: Context): Boolean = prefs(c).getBoolean(KEY_UNTIL_OFF, true)

    /** What the tile cycles through. 0 means "until turned off". */
    fun steps(c: Context): IntArray {
        val list = minutes(c).toMutableList()
        if (untilOff(c)) list.add(0)
        return list.toIntArray()
    }

    fun save(c: Context, list: List<Int>) {
        val clean = list.filter { it in 1..MAX_MINUTES }.distinct().sorted().take(MAX_COUNT)
        if (clean.isEmpty()) return
        prefs(c).edit().putString(KEY_MINUTES, clean.joinToString(",")).apply()
    }

    fun setUntilOff(c: Context, on: Boolean) {
        prefs(c).edit().putBoolean(KEY_UNTIL_OFF, on).apply()
    }

    fun reset(c: Context) {
        prefs(c).edit().remove(KEY_MINUTES).remove(KEY_UNTIL_OFF).apply()
    }

    fun label(min: Int): String = when {
        min == 0 -> "Until off"
        min < 60 -> "$min min"
        min % 60 == 0 -> "${min / 60} hr"
        else -> "${min / 60} hr ${min % 60} min"
    }

    /** "5 min → 15 min → 30 min → 1 hr → Until off" (the last tap after this turns it off). */
    fun cycleText(c: Context): String =
        steps(c).joinToString(" → ") { label(it) }

    /** Which step comes after [current]? null means: turn it off. */
    fun nextAfter(current: Int, steps: IntArray): Int? {
        if (current == 0) {
            val i = steps.indexOf(0)
            return if (i >= 0) steps.getOrNull(i + 1) else null
        }
        val i = steps.indexOf(current)
        if (i >= 0) return steps.getOrNull(i + 1)
        // The list was edited while a timer ran: jump to the next longer step.
        return steps.firstOrNull { it > current } ?: steps.firstOrNull { it == 0 }
    }
}
