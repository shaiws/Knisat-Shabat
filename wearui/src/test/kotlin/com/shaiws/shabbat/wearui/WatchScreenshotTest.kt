package com.shaiws.shabbat.wearui

import android.view.ContextThemeWrapper
import android.widget.FrameLayout
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders.Clickable
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.renderer.TileRenderer
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenOrientation
import com.android.resources.ScreenRound
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.CityTimes
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.ISRAEL
import com.shaiws.shabbat.core.Periods
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.Executor
import org.junit.Rule
import org.junit.Test

class WatchScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenHeight = 450, screenWidth = 450, density = Density.XHIGH, xdpi = 320, ydpi = 320,
            softButtons = false, screenRound = ScreenRound.ROUND, orientation = ScreenOrientation.PORTRAIT),
        theme = "android:Theme.DeviceDefault",
        supportsRtl = true,
    )

    /** The Vayechi row of a sample response. */
    private val records = listOf(
        DayRecord(LocalDate.parse("2026-12-26"), "ויחי", "ט״ז טבת ה׳תשפ״ז", "שבת",
            mapOf(City.TEL_AVIV to CityTimes(LocalTime.of(16, 21), LocalTime.of(17, 23)))),
    )
    private val now = LocalDateTime.parse("2026-12-25T15:15").atZone(ISRAEL).toInstant()

    @Test fun app() = paparazzi.snapshot { WatchScreen(WatchState(City.TEL_AVIV, records, now)) }

    @Test fun tile() {
        val context = ContextThemeWrapper(paparazzi.context, android.R.style.Theme_DeviceDefault)
        val parent = FrameLayout(context).apply { setBackgroundColor(0xFF000000.toInt()) }
        val period = Periods.build(records, City.TEL_AVIV).first()
        val layout = LayoutElementBuilders.Layout.Builder()
            .setRoot(tileLayout(period, Clickable.Builder().setId("open").build(), rtlSystem = false)).build()
        val renderer = TileRenderer(context, Executor { it.run() }) { }
        renderer.inflateAsync(layout, ResourceBuilders.Resources.Builder().setVersion("1").build(), parent)
        paparazzi.snapshot(parent)
    }
}
