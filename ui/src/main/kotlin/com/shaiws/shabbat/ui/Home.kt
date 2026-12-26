package com.shaiws.shabbat.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Period
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.core.Status
import com.shaiws.shabbat.core.label
import com.shaiws.shabbat.core.samePeriod
import java.time.Instant

data class HomeState(
    val city: City,
    val records: List<DayRecord>,
    val now: Instant,
    val loading: Boolean = false,
    val error: Boolean = false,
)

@Composable
fun HomeScreen(
    state: HomeState,
    onCityMenu: () -> Unit = {},
    onCity: (City) -> Unit = {},
    onDates: () -> Unit = {},
    onSettings: () -> Unit = {},
    onParasha: (DayRecord) -> Unit = {},
    onRetry: () -> Unit = {},
) {
    val periods = Periods.build(state.records, state.city)
    val status = Periods.status(periods, state.now)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onCityMenu).padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(state.city.he, fontSize = 22.sp)
                Glyph(R.drawable.ic_arrow_drop_down, label = "בחירת עיר")
            }
            Spacer(Modifier.weight(1f))
            BarButton(R.drawable.ic_calendar_month, "כל התאריכים", onDates)
            BarButton(R.drawable.ic_settings, "הגדרות", onSettings)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (status == null) {
                Empty(state, onRetry)
            } else {
                Hero(status, state.now, onParasha)
                SectionTitle("כל הערים")
                CityTable(state, status.period, onCity)
                val next = periods.dropWhile { it != status.period }.drop(1).take(3)
                if (next.isNotEmpty()) {
                    SectionTitle(if (next.all { p -> p.records.all { it.isShabbat } }) "שבתות הבאות" else "בהמשך")
                    SoftCard { next.forEach { UpcomingRow(it, onParasha) } }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("© מקור המידע: המשרד לשירותי דת · אפליקציה לא רשמית", Modifier.fillMaxWidth().padding(vertical = 9.dp),
            textAlign = TextAlign.Center, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Empty(state: HomeState, onRetry: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            when {
                state.loading -> "טוען זמנים…"
                state.error -> "לא הצלחנו להביא את הזמנים. בדקו את החיבור לאינטרנט."
                else -> "אין עדיין זמנים להצגה."
            },
            textAlign = TextAlign.Center,
        )
        if (!state.loading) TextButton(onClick = onRetry) { Text("לנסות שוב") }
    }
}

@Composable
private fun Candle() = Image(painterResource(R.drawable.art_candle), contentDescription = null, modifier = Modifier.size(34.dp, 102.dp))

@Composable
private fun Hero(status: Status, now: Instant, onParasha: (DayRecord) -> Unit) {
    val x = LocalExtra.current
    val p = status.period
    val shape = RoundedCornerShape(26.dp)
    Column(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth().shadow(3.dp, shape).clip(shape).background(x.hero)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Candle()
            Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onParasha(p.main) },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(p.title, color = x.onHero, fontFamily = Serif, fontWeight = FontWeight.Black,
                    fontSize = if (p.title.length > 14) 28.sp else 38.sp, lineHeight = 42.sp, textAlign = TextAlign.Center)
                Text(p.main.hebDate, color = x.onHero.copy(alpha = .82f), fontFamily = Serif, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Candle()
        }
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val start = p.start.toLocalDate()
            val end = p.end.toLocalDate()
            TimeBox(R.drawable.ic_candle, "כניסה · ${Hebrew.weekday(start)} ${Hebrew.dayMonth(start)}", Hebrew.time(p.start.toLocalTime()), Modifier.weight(1f))
            TimeBox(R.drawable.ic_bedtime, "יציאה · ${Hebrew.weekday(end)} ${Hebrew.dayMonth(end)}", Hebrew.time(p.end.toLocalTime()), Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(status.label(), color = x.onHero, fontSize = 16.sp)
            Text(Hebrew.countdown(now, status.target.toInstant()), color = x.warm, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(x.heroBox)) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(Periods.progress(status, now)).clip(RoundedCornerShape(3.dp)).background(x.warm))
        }
    }
}

@Composable
private fun TimeBox(icon: Int, label: String, time: String, modifier: Modifier) {
    val x = LocalExtra.current
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(x.heroBox).padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(icon, 18.dp, x.warm)
            Spacer(Modifier.width(6.dp))
            Text(label, color = x.heroVar, fontSize = 13.sp, maxLines = 1)
        }
        TimeText(time, 46, color = x.onHero)
    }
}

@Composable
private fun CityTable(state: HomeState, period: Period, onCity: (City) -> Unit) {
    val x = LocalExtra.current
    SoftCard {
        Column(Modifier.padding(8.dp, 8.dp, 8.dp, 4.dp)) {
            TableRow(Modifier.clip(RoundedCornerShape(14.dp)).background(x.tint).height(36.dp)) {
                Text("עיר", Modifier.weight(1f), fontSize = 14.sp, color = x.tableHead, fontWeight = FontWeight.Medium)
                listOf("כניסה", "יציאה").forEach {
                    Text(it, Modifier.width(86.dp), fontSize = 14.sp, color = x.tableHead, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                }
            }
            City.entries.forEach { city ->
                val p = samePeriod(state.records, city, period)
                val selected = city == state.city
                val weight = if (selected) FontWeight.Medium else FontWeight.Normal
                TableRow(Modifier.clip(RoundedCornerShape(12.dp)).background(if (selected) x.selected else x.card)
                    .clickable { onCity(city) }.height(40.dp)) {
                    Text(city.he, Modifier.weight(1f), fontSize = 17.sp, fontWeight = weight)
                    listOf(p?.start, p?.end).forEach {
                        TimeText(it?.let { t -> Hebrew.time(t.toLocalTime()) } ?: "–", 19, Modifier.width(86.dp), weight = weight)
                    }
                }
            }
        }
    }
}

@Composable
private fun TableRow(modifier: Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) =
    Row(modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, content = content)

@Composable
private fun UpcomingRow(p: Period, onParasha: (DayRecord) -> Unit) {
    val x = LocalExtra.current
    val date = p.main.date
    Row(Modifier.fillMaxWidth().clickable { onParasha(p.main) }.padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically) {
        DateTile(date.dayOfMonth.toString(), Hebrew.monthShort(date))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(p.title, fontFamily = Serif, fontWeight = FontWeight.Black, fontSize = 20.sp, color = x.heading, maxLines = 1)
            Text(p.main.hebDayMonth, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TimeText(Hebrew.time(p.start.toLocalTime()), 16, Modifier.width(54.dp))
        TimeText(Hebrew.time(p.end.toLocalTime()), 16, Modifier.width(54.dp))
    }
}
