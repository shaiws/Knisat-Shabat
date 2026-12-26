package com.shaiws.shabbat.wear

import android.view.View
import androidx.concurrent.futures.CallbackToFutureAdapter
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.ListenableFuture
import com.shaiws.shabbat.core.Period
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.wearui.tileLayout
import java.time.Instant

class ShabbatTileService : TileService() {
    private fun <T> now(value: T): ListenableFuture<T> = CallbackToFutureAdapter.getFuture { it.set(value); "tile" }

    override fun onTileRequest(requestParams: RequestBuilders.TileRequest): ListenableFuture<TileBuilders.Tile> {
        WatchData.refreshIfStale(this)
        val periods = Periods.build(WatchData.repository(this).cached(), WatchData.city(this))
            .filter { it.end.toInstant().isAfter(Instant.now()) }.take(4)
        val open = ModifiersBuilders.Clickable.Builder()
            .setId("open")
            .setOnClick(
                ActionBuilders.LaunchAction.Builder().setAndroidActivity(
                    ActionBuilders.AndroidActivity.Builder().setPackageName(packageName)
                        .setClassName(MainActivity::class.java.name).build()
                ).build()
            )
            .build()
        val rtl = resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL

        fun entry(period: Period?, from: Long?, until: Long?): TimelineBuilders.TimelineEntry {
            val builder = TimelineBuilders.TimelineEntry.Builder().setLayout(
                LayoutElementBuilders.Layout.Builder().setRoot(tileLayout(period, open, rtl)).build()
            )
            if (from != null && until != null) {
                builder.setValidity(TimelineBuilders.TimeInterval.Builder().setStartMillis(from).setEndMillis(until).build())
            }
            return builder.build()
        }
        // Each entry takes over when the one before it has ended, with no request to the app.
        val timeline = TimelineBuilders.Timeline.Builder().addTimelineEntry(entry(periods.firstOrNull(), null, null))
        periods.drop(1).forEachIndexed { i, p ->
            timeline.addTimelineEntry(entry(p, periods[i].end.toInstant().toEpochMilli(), p.end.toInstant().toEpochMilli()))
        }
        return now(
            TileBuilders.Tile.Builder().setResourcesVersion("1").setTileTimeline(timeline.build())
                .setFreshnessIntervalMillis(6 * 60 * 60 * 1000L).build()
        )
    }

    override fun onTileResourcesRequest(requestParams: RequestBuilders.ResourcesRequest): ListenableFuture<ResourceBuilders.Resources> =
        now(ResourceBuilders.Resources.Builder().setVersion("1").build())
}
