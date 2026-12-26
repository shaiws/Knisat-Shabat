package com.shaiws.shabbat

import android.content.Context
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.ReminderPrefs
import com.shaiws.shabbat.core.Repository
import java.io.File

/** Settings, kept in SharedPreferences. */
class Store(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    /** False until the user picks one; the app asks on first run. */
    val cityChosen: Boolean get() = prefs.contains("city")

    var city: City
        get() = City.of(prefs.getString("city", null))
        set(v) = prefs.edit().putString("city", v.name).apply()

    var reminders: ReminderPrefs
        get() = ReminderPrefs(
            beforeEntry = prefs.getBoolean("beforeEntry", true),
            minutesBefore = prefs.getInt("minutesBefore", 40),
            morningOfEntry = prefs.getBoolean("morning", true),
            atExit = prefs.getBoolean("atExit", false),
        )
        set(v) = prefs.edit().putBoolean("beforeEntry", v.beforeEntry).putInt("minutesBefore", v.minutesBefore)
            .putBoolean("morning", v.morningOfEntry).putBoolean("atExit", v.atExit).apply()

    var toWatch: Boolean
        get() = prefs.getBoolean("toWatch", true)
        set(v) = prefs.edit().putBoolean("toWatch", v).apply()
}

fun repository(context: Context) = Repository(File(context.filesDir, "times.json"))
