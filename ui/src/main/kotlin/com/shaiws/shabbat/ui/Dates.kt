package com.shaiws.shabbat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Period
import com.shaiws.shabbat.core.Periods

enum class DatesFilter(val he: String) {
    ALL("הכול"), SHABBAT("שבתות"), HOLIDAYS("חגים");

    fun matches(p: Period) = when (this) {
        ALL -> true
        SHABBAT -> p.records.any { it.isShabbat }
        HOLIDAYS -> p.records.any { it.isHoliday }
    }
}

@Composable
fun ScreenBar(title: String, onBack: () -> Unit, action: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        BarButton(R.drawable.ic_arrow_forward, "חזרה", onBack)
        Text(title, Modifier.weight(1f).padding(horizontal = 4.dp), fontFamily = Serif, fontWeight = FontWeight.Bold,
            fontSize = 26.sp, color = LocalExtra.current.heading)
        action()
    }
}

/** The upcoming periods that pass [filter], soonest first. */
fun datesList(records: List<DayRecord>, city: City, filter: DatesFilter, now: java.time.Instant): List<Period> =
    Periods.build(records, city).filter { it.end.toInstant().isAfter(now) && filter.matches(it) }

@Composable
fun DatesScreen(
    periods: List<Period>,
    city: City,
    filter: DatesFilter,
    onFilter: (DatesFilter) -> Unit = {},
    onBack: () -> Unit = {},
    onPickDate: () -> Unit = {},
    onItem: (DayRecord) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenBar("כל התאריכים", onBack) { BarButton(R.drawable.ic_calendar_today, "בחירת תאריך", onPickDate) }
        TabRow(selectedTabIndex = filter.ordinal, containerColor = MaterialTheme.colorScheme.background, divider = {}) {
            DatesFilter.entries.forEach { f ->
                Tab(selected = f == filter, onClick = { onFilter(f) }, text = { Text(f.he, fontSize = 14.sp) },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (periods.isEmpty()) {
            Text("אין תאריכים להצגה.", Modifier.padding(32.dp))
            return@Column
        }
        LazyColumn(Modifier.weight(1f), state = listState) {
            periods.forEachIndexed { index, p ->
                val month = Hebrew.monthTitle(p.main.date)
                val newMonth = index == 0 || Hebrew.monthTitle(periods[index - 1].main.date) != month
                item(key = p.start.toEpochSecond()) {
                    Column {
                        if (newMonth) SectionTitle(month)
                        DateCard(p, onItem)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
        Text("${city.he} · מקור המידע: המשרד לשירותי דת", Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp),
            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DateCard(p: Period, onItem: (DayRecord) -> Unit) {
    val date = p.main.date
    SoftCard {
        Column(Modifier.clickable { onItem(p.main) }.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DateTile(date.dayOfMonth.toString(), Hebrew.weekday(date))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(p.title, fontSize = 20.sp, fontFamily = Serif, fontWeight = FontWeight.Bold)
                    Text(p.main.hebDayMonth, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val start = p.start.toLocalDate()
                val end = p.end.toLocalDate()
                TintBox(R.drawable.ic_candle, "כניסה · ${Hebrew.weekday(start)} ${Hebrew.dayMonth(start)}", Hebrew.time(p.start.toLocalTime()), Modifier.weight(1f))
                TintBox(R.drawable.ic_bedtime, "יציאה · ${Hebrew.weekday(end)} ${Hebrew.dayMonth(end)}", Hebrew.time(p.end.toLocalTime()), Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TintBox(icon: Int, label: String, time: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(LocalExtra.current.tint).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(icon, 16.dp)
            Spacer(Modifier.width(6.dp))
            Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        TimeText(time, 28)
    }
}
