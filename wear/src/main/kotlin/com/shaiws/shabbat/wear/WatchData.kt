package com.shaiws.shabbat.wear

import android.content.ComponentName
import android.content.Context
import androidx.wear.tiles.TileService
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.Repository
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread

/** The watch keeps its own copy of the times; only the chosen city comes from the phone. */
object WatchData {
    private val refreshing = AtomicBoolean(false)

    fun repository(context: Context) = Repository(File(context.filesDir, "times.json"))

    fun city(context: Context): City =
        City.of(context.getSharedPreferences("settings", Context.MODE_PRIVATE).getString("city", null))

    fun setCity(context: Context, city: City) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit().putString("city", city.name).apply()
        redraw(context)
    }

    /** Fetches in the background when the copy is old, then redraws the tile and the watch face. */
    fun refreshIfStale(context: Context, done: () -> Unit = {}) {
        val app = context.applicationContext
        if (!repository(app).isStale() || !refreshing.compareAndSet(false, true)) return
        thread {
            val ok = runCatching { repository(app).refresh() }.isSuccess
            refreshing.set(false)
            if (ok) {
                redraw(app)
                done()
            }
        }
    }

    fun redraw(context: Context) {
        TileService.getUpdater(context).requestUpdate(ShabbatTileService::class.java)
        ComplicationDataSourceUpdateRequester
            .create(context, ComponentName(context, CandleComplicationService::class.java))
            .requestUpdateAll()
    }
}
