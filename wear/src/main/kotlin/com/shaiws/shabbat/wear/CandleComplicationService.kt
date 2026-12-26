package com.shaiws.shabbat.wear

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataTimeline
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingTimelineComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.TimeInterval
import androidx.wear.watchface.complications.datasource.TimelineEntry
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Periods
import java.time.Instant

/** On the watch face: candle lighting time until Shabbat comes in, then the time it goes out. */
class CandleComplicationService : SuspendingTimelineComplicationDataSourceService() {

    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationDataTimeline? {
        if (request.complicationType != ComplicationType.SHORT_TEXT) return null
        WatchData.refreshIfStale(this)
        val periods = Periods.build(WatchData.repository(this).cached(), WatchData.city(this))
            .filter { it.end.toInstant().isAfter(Instant.now()) }.take(8)
        if (periods.isEmpty()) return ComplicationDataTimeline(data("--:--", "שבת", false), emptyList())
        val entries = mutableListOf<TimelineEntry>()
        var from = Instant.now().minusSeconds(60)
        periods.forEach { p ->
            val start = p.start.toInstant()
            val end = p.end.toInstant()
            if (start.isAfter(from)) {
                entries += TimelineEntry(TimeInterval(from, start), data(Hebrew.time(p.start.toLocalTime()), "נרות", false))
            }
            entries += TimelineEntry(TimeInterval(maxOf(start, from), end), data(Hebrew.time(p.end.toLocalTime()), "יציאה", true))
            from = end
        }
        return ComplicationDataTimeline(data("--:--", "שבת", false), entries)
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? =
        if (type == ComplicationType.SHORT_TEXT) data("16:21", "נרות", false) else null

    private fun data(time: String, title: String, out: Boolean): ShortTextComplicationData {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val icon = if (out) com.shaiws.shabbat.wearui.R.drawable.ic_bedtime else com.shaiws.shabbat.wearui.R.drawable.ic_candle
        return ShortTextComplicationData.Builder(
            PlainComplicationText.Builder(time).build(),
            PlainComplicationText.Builder("$title $time").build(),
        )
            .setTitle(PlainComplicationText.Builder(title).build())
            .setMonochromaticImage(MonochromaticImage.Builder(Icon.createWithResource(this, icon)).build())
            .setTapAction(open)
            .build()
    }
}
