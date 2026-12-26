package com.shaiws.shabbat.wearui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.ISRAEL
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.core.Status
import com.shaiws.shabbat.core.label
import java.time.Instant

internal val Warm = Color(0xFFFFC978)
internal val Box1 = Color(0xFF243A66)
internal val Muted = Color(0xFFB4BACA)

data class WatchState(val city: City, val records: List<DayRecord>, val now: Instant)

@Composable
fun WatchScreen(state: WatchState, onCity: () -> Unit = {}) {
    val status = Periods.status(Periods.build(state.records, state.city), state.now)
    val clock = state.now.atZone(ISRAEL).toLocalTime()
    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                Ltr(Hebrew.time(clock), 12, Modifier.align(Alignment.TopCenter).padding(top = 10.dp))
                Column(Modifier.align(Alignment.Center).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (status == null) {
                        Text("ממתין לזמנים.\nצריך חיבור לאינטרנט.", textAlign = TextAlign.Center, fontSize = 13.sp, color = Color.White)
                        return@Column
                    }
                    val upcoming = status is Status.Upcoming
                    Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painterResource(if (upcoming) R.drawable.ic_candle else R.drawable.ic_bedtime), null, Modifier.size(16.dp), tint = Warm)
                        Spacer(Modifier.width(4.dp))
                        Text(status.label(), fontSize = 13.sp, color = Warm)
                    }
                    Ltr(Hebrew.time(status.target.toLocalTime()), 50)
                    Box(Modifier.clip(RoundedCornerShape(99.dp)).background(Box1).padding(horizontal = 14.dp, vertical = 2.dp)) {
                        Text("בעוד ${Hebrew.shortCountdown(state.now, status.target.toInstant())}", fontSize = 13.sp, color = Color.White)
                    }
                    val other = if (upcoming) "יציאה ${Hebrew.time(status.period.end.toLocalTime())}" else status.period.main.title
                    Text("$other · ${state.city.he}", Modifier.padding(top = 8.dp).clickable(onClick = onCity), fontSize = 12.sp, color = Muted)
                }
            }
        }
    }
}

@Composable
private fun Ltr(text: String, size: Int, modifier: Modifier = Modifier) =
    Text(text, modifier, color = Color.White, fontSize = size.sp, lineHeight = (size * 1.15f).sp,
        style = TextStyle(textDirection = TextDirection.Ltr, fontFeatureSettings = "tnum"), maxLines = 1)
