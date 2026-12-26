package com.shaiws.shabbat.ui

import android.content.Context
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.core.Status
import com.shaiws.shabbat.core.label
import java.time.Duration
import java.time.Instant

/** Builds the two home screen widgets. The countdown ticks by itself once it is under a day. */
object Widgets {
    fun wide(context: Context, records: List<DayRecord>, city: City, now: Instant): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_wide)
        val status = Periods.status(Periods.build(records, city), now)
        views.setTextViewText(R.id.city, city.he)
        if (status == null) {
            views.setTextViewText(R.id.title, "פתחו את האפליקציה לעדכון")
            views.setTextViewText(R.id.entry, "--:--")
            views.setTextViewText(R.id.exit, "--:--")
            views.setTextViewText(R.id.count_label, "")
            views.setViewVisibility(R.id.count, View.GONE)
            return views
        }
        val p = status.period
        views.setTextViewText(R.id.title, p.title)
        views.setTextViewText(R.id.entry, Hebrew.time(p.start.toLocalTime()))
        views.setTextViewText(R.id.exit, Hebrew.time(p.end.toLocalTime()))
        val left = Duration.between(now, status.target.toInstant()).toMillis()
        if (left < Duration.ofDays(1).toMillis()) {
            views.setTextViewText(R.id.count_label, "${status.label()} בעוד")
            views.setViewVisibility(R.id.count, View.VISIBLE)
            views.setChronometerCountDown(R.id.count, true)
            views.setChronometer(R.id.count, SystemClock.elapsedRealtime() + left, null, true)
        } else {
            val d = status.target.toLocalDate()
            views.setTextViewText(R.id.count_label, "${status.label()} ביום ${Hebrew.weekday(d)} ${Hebrew.dayMonth(d)}")
            views.setViewVisibility(R.id.count, View.GONE)
        }
        return views
    }

    fun small(context: Context, records: List<DayRecord>, city: City, now: Instant): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_small)
        val status = Periods.status(Periods.build(records, city), now)
        if (status == null) {
            views.setTextViewText(R.id.label, "זמני שבת")
            views.setTextViewText(R.id.time, "--:--")
            views.setTextViewText(R.id.footer, "פתחו לעדכון")
            views.setProgressBar(R.id.progress, 1000, 0, false)
            return views
        }
        views.setTextViewText(R.id.label, status.label())
        views.setImageViewResource(R.id.icon, if (status is Status.Upcoming) R.drawable.ic_candle else R.drawable.ic_bedtime)
        views.setTextViewText(R.id.time, Hebrew.time(status.target.toLocalTime()))
        views.setTextViewText(R.id.footer, "${status.period.main.name} · ${city.he}")
        views.setProgressBar(R.id.progress, 1000, (Periods.progress(status, now) * 1000).toInt(), false)
        return views
    }
}
