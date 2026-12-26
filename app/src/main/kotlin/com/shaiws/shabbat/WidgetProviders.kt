package com.shaiws.shabbat

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.shaiws.shabbat.ui.Widgets
import java.time.Instant

class WideWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = updateWidgets(context)
}

class SmallWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) = updateWidgets(context)
}

fun updateWidgets(context: Context) {
    val manager = AppWidgetManager.getInstance(context)
    val wide = manager.getAppWidgetIds(ComponentName(context, WideWidget::class.java))
    val small = manager.getAppWidgetIds(ComponentName(context, SmallWidget::class.java))
    if (wide.isEmpty() && small.isEmpty()) return
    val records = repository(context).cached()
    val city = Store(context).city
    val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
    fun push(ids: IntArray, views: android.widget.RemoteViews) {
        if (ids.isEmpty()) return
        views.setOnClickPendingIntent(android.R.id.background, open)
        manager.updateAppWidget(ids, views)
    }
    push(wide, Widgets.wide(context, records, city, Instant.now()))
    push(small, Widgets.small(context, records, city, Instant.now()))
}
