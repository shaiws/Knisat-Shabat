package com.shaiws.shabbat.ui

import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenRatio
import com.android.resources.ScreenSize
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.ReminderPrefs
import org.junit.Rule
import org.junit.Test

class ScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        // A 1080 x 2340 phone.
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenHeight = 2340, screenWidth = 1080, density = Density.create(420),
            xdpi = 420, ydpi = 420, softButtons = false, ratio = ScreenRatio.LONG, size = ScreenSize.NORMAL),
        theme = "android:Theme.Material.Light.NoActionBar",
        supportsRtl = true,
    )

    private val home = HomeState(City.TEL_AVIV, Sample.records, Sample.friday)

    @Test fun home() = paparazzi.snapshot { ShabbatTheme(dark = false) { HomeScreen(home) } }
    @Test fun homeDark() = paparazzi.snapshot { ShabbatTheme(dark = true) { HomeScreen(home) } }
    @Test fun homeDuring() = paparazzi.snapshot { ShabbatTheme(dark = false) { HomeScreen(home.copy(now = Sample.at("2026-12-26T14:00"))) } }
    @Test fun dates() = paparazzi.snapshot {
        ShabbatTheme(dark = false) {
            DatesScreen(datesList(Sample.records, City.TEL_AVIV, DatesFilter.HOLIDAYS, Sample.friday), City.TEL_AVIV, DatesFilter.HOLIDAYS)
        }
    }
    @Test fun settings() = paparazzi.snapshot {
        ShabbatTheme(dark = false) { SettingsScreen(SettingsState(City.TEL_AVIV, ReminderPrefs(), true, "עודכן היום ב־15:00")) }
    }

    @Test fun city() = paparazzi.snapshot {
        val home = HomeState(City.TEL_AVIV, Sample.records.take(1), Sample.friday)
        ShabbatTheme(dark = false) {
            HomeScreen(home)
            CityDialog(City.TEL_AVIV, mapOf(City.JERUSALEM to "16:07 – 17:22", City.TEL_AVIV to "16:21 – 17:23",
                City.HAIFA to "16:10 – 17:21", City.BEER_SHEVA to "16:24 – 17:25"), {}, {})
        }
    }

    @Test fun widgets() {
        val context = paparazzi.context
        val density = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(60), dp(20), dp(20))
            setBackgroundColor(0xFF4E5D6C.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        fun add(views: android.widget.RemoteViews, w: Int, h: Int) {
            val holder = FrameLayout(context)
            val view = views.apply(context, holder)
            // The test clock does not tick like a phone's, so show the countdown the phone would.
            view.findViewById<android.widget.Chronometer>(R.id.count)?.format = "1:06:00"
            holder.addView(view)
            root.addView(holder, LinearLayout.LayoutParams(dp(w), dp(h)).apply { bottomMargin = dp(24) })
        }
        add(Widgets.wide(context, Sample.records, City.TEL_AVIV, Sample.friday), 370, 184)
        add(Widgets.small(context, Sample.records, City.TEL_AVIV, Sample.friday), 176, 176)
        paparazzi.snapshot(root)
    }
}
