package com.shaiws.shabbat.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenOrientation
import com.android.resources.ScreenRatio
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.ReminderPrefs
import org.junit.Rule
import org.junit.Test

private fun config(w: Int, h: Int, dpi: Int) = DeviceConfig.PIXEL_5.copy(
    screenWidth = w, screenHeight = h, density = Density.create(dpi), xdpi = dpi, ydpi = dpi, softButtons = false,
    orientation = if (w > h) ScreenOrientation.LANDSCAPE else ScreenOrientation.PORTRAIT, ratio = ScreenRatio.NOTLONG,
)

private fun paparazziFor(w: Int, h: Int, dpi: Int) = Paparazzi(
    // In landscape Paparazzi takes the long side from screenHeight.
    deviceConfig = if (w > h) config(h, w, dpi).copy(orientation = ScreenOrientation.LANDSCAPE) else config(w, h, dpi),
    theme = "android:Theme.Material.Light.NoActionBar", supportsRtl = true,
)

/** Google Play phone screenshots (9:16). Only the real Vayechi row is shown. */
class PlayPhoneTest {
    @get:Rule val paparazzi = paparazziFor(1080, 1920, 420)
    private val real = HomeState(City.TEL_AVIV, Sample.records.take(1), Sample.friday)

    @Test fun play1Home() = paparazzi.snapshot { ShabbatTheme(dark = false) { HomeScreen(real) } }
    @Test fun play2Dark() = paparazzi.snapshot { ShabbatTheme(dark = true) { HomeScreen(real) } }
    @Test fun play3During() = paparazzi.snapshot { ShabbatTheme(dark = false) { HomeScreen(real.copy(now = Sample.at("2026-12-26T14:00"))) } }
    @Test fun play4Settings() = paparazzi.snapshot {
        ShabbatTheme(dark = false) { SettingsScreen(SettingsState(City.TEL_AVIV, ReminderPrefs(), true, "עודכן היום ב־15:00")) }
    }
}

class PlayFeatureGraphicTest {
    @get:Rule val paparazzi = paparazziFor(1024, 500, 160)

    @Test fun feature() = paparazzi.snapshot {
        ShabbatTheme(dark = false) {
            Row(Modifier.fillMaxSize().background(Color(0xFF1D3A6E)), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
                Candle()
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("זמני שבת וחג", color = Color.White, fontFamily = Serif, fontWeight = FontWeight.Black, fontSize = 88.sp)
                    Text("כניסה, יציאה ותזכורות", color = Color(0xFFFFC978), fontSize = 36.sp)
                }
                Candle()
            }
        }
    }

    @Composable
    private fun Candle() = Image(painterResource(R.drawable.art_candle), null, Modifier.size(100.dp, 300.dp))
}

class PlayIconTest {
    @get:Rule val paparazzi = paparazziFor(700, 340, 160)

    /** The launcher icon as a round and a rounded-square launcher show it. */
    @Test fun icon() = paparazzi.snapshot {
        Row(Modifier.fillMaxSize().background(Color(0xFFECEEF3)), Arrangement.SpaceEvenly, Alignment.CenterVertically) {
            Masked(CircleShape)
            Masked(RoundedCornerShape(80.dp))
        }
    }

    @Composable
    private fun Masked(shape: Shape) = Box(Modifier.size(288.dp).clip(shape), Alignment.Center) {
        // The launcher shows the middle two thirds of the adaptive icon.
        listOf(com.shaiws.shabbat.ui.R.drawable.play_icon_background, com.shaiws.shabbat.ui.R.drawable.play_icon_foreground).forEach {
            Image(painterResource(it), null, Modifier.requiredSize(432.dp))
        }
    }
}
