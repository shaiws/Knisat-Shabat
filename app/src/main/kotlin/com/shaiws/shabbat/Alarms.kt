package com.shaiws.shabbat

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.core.Reminders
import java.time.Instant

/** One alarm at a time: the next reminder or the next moment the widgets must change. */
object Alarms {
    fun exactAllowed(context: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun schedule(context: Context, after: Instant = Instant.now()) {
        val store = Store(context)
        val periods = Periods.build(repository(context).cached(), store.city)
        val events = Reminders.events(periods, store.city, store.reminders, after)
        val alarms = context.getSystemService(AlarmManager::class.java)
        val first = events.firstOrNull()
        val intent = Intent(context, AlarmReceiver::class.java)
        if (first != null) {
            val notices = events.filter { it.at == first.at && it.title != null }
            intent.putExtra("at", first.at.toEpochMilli())
            intent.putExtra("titles", notices.map { it.title!! }.toTypedArray())
            intent.putExtra("texts", notices.map { it.text.orEmpty() }.toTypedArray())
        }
        val pending = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (first == null) {
            alarms.cancel(pending)
            return
        }
        if (Build.VERSION.SDK_INT < 31 || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, first.at.toEpochMilli(), pending)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, first.at.toEpochMilli(), pending)
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val at = intent.getLongExtra("at", 0L)
        val titles = intent.getStringArrayExtra("titles").orEmpty()
        val texts = intent.getStringArrayExtra("texts").orEmpty()
        // A reminder that arrives very late (phone was off) would only mislead.
        if (System.currentTimeMillis() - at < 20 * 60_000) {
            titles.forEachIndexed { i, title -> notify(context, i, title, texts.getOrElse(i) { "" }) }
        }
        updateWidgets(context)
        Alarms.schedule(context, maxOf(Instant.now(), Instant.ofEpochMilli(at)))
    }

    private fun notify(context: Context, id: Int, title: String, text: String) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannel("reminders", context.getString(R.string.channel_reminders), NotificationManager.IMPORTANCE_HIGH)
        )
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val note = NotificationCompat.Builder(context, "reminders")
            .setSmallIcon(com.shaiws.shabbat.ui.R.drawable.ic_candle)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            // A local-only notification is not copied to the watch.
            .setLocalOnly(!Store(context).toWatch)
            .build()
        try {
            manager.notify(id + 1, note)
        } catch (_: SecurityException) {
            // Permission was withdrawn between the check and the call.
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        updateWidgets(context)
        Alarms.schedule(context)
        RefreshWorker.schedule(context)
    }
}
