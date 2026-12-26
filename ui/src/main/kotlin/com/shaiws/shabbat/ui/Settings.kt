package com.shaiws.shabbat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.ReminderPrefs

data class SettingsState(
    val city: City,
    val prefs: ReminderPrefs,
    val toWatch: Boolean,
    val updated: String,
    /** False when Android has not allowed reminders at an exact time. */
    val exactAllowed: Boolean = true,
    val watchInstalled: Boolean = false,
)

fun minutesLabel(m: Int) = if (m == 60) "שעה" else "$m דקות"

@Composable
fun SettingsScreen(
    state: SettingsState,
    onBack: () -> Unit = {},
    onPrefs: (ReminderPrefs) -> Unit = {},
    onMinutes: () -> Unit = {},
    onCity: () -> Unit = {},
    onToWatch: (Boolean) -> Unit = {},
    onRefresh: () -> Unit = {},
    onInstallWatch: () -> Unit = {},
    onAllowExact: () -> Unit = {},
    onAbout: () -> Unit = {},
) {
    val p = state.prefs
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenBar("הגדרות", onBack)
        Column(Modifier.verticalScroll(rememberScrollState())) {
            SectionTitle("תזכורות")
            SoftCard {
                if (!state.exactAllowed) Pref("תזכורות בזמן המדויק", "אנדרואיד עלול לאחר אותן. לחצו כדי לאשר", onClick = onAllowExact)
                Pref("לפני כניסת שבת וחג", "תזכורת להדלקת נרות", p.beforeEntry) { onPrefs(p.copy(beforeEntry = !p.beforeEntry)) }
                Pref("כמה זמן לפני", minutesLabel(p.minutesBefore), onClick = onMinutes)
                Pref("ביום הכניסה בבוקר", "זמן הכניסה של היום, ב־09:00", p.morningOfEntry) { onPrefs(p.copy(morningOfEntry = !p.morningOfEntry)) }
                Pref("צאת שבת וחג", "התראה בזמן היציאה", p.atExit) { onPrefs(p.copy(atExit = !p.atExit)) }
            }
            SectionTitle("כללי")
            SoftCard {
                Pref("עיר", state.city.he, onClick = onCity)
                Pref("שעון", "שליחת התזכורות גם לשעון", state.toWatch) { onToWatch(!state.toWatch) }
                Pref("התקנה בשעון", if (state.watchInstalled) "מותקנת בשעון" else "פתיחת חנות Play בשעון", onClick = onInstallWatch)
                Pref("עדכון הזמנים", state.updated, onClick = onRefresh)
                Pref("אודות ופרטיות", "אפליקציה לא רשמית · מקור: data.gov.il", onClick = onAbout)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Pref(title: String, summary: String, checked: Boolean? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp)
            Text(summary, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (checked != null) {
            Spacer(Modifier.width(16.dp))
            Switch(checked = checked, onCheckedChange = { onClick() })
        }
    }
}

@Composable
private fun RadioRow(selected: Boolean, label: String, trailing: String = "", onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().selectable(selected = selected, onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = null)
        Text(label, Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp), fontSize = 16.sp)
        if (trailing.isNotEmpty()) TimeText(trailing, 14, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** [times] is this week's "entry – exit" for each city, when known. */
@Composable
fun CityDialog(selected: City, times: Map<City, String>, onPick: (City) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("בחירת עיר") },
        text = {
            Column {
                City.entries.forEach { c -> RadioRow(c == selected, c.he, times[c] ?: "") { onPick(c) } }
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Text("אלה הערים שיש להן זמנים רשמיים. בחרו את העיר הקרובה אליכם.", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("סגירה") } },
    )
}

@Composable
fun MinutesDialog(selected: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("כמה זמן לפני") },
        text = { Column { listOf(60, 40, 30, 20).forEach { m -> RadioRow(m == selected, minutesLabel(m)) { onPick(m) } } } },
        confirmButton = { TextButton(onClick = onDismiss) { Text("ביטול") } },
    )
}

/** The same points as the published privacy policy (play/privacy-policy.md). */
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("אודות ופרטיות") },
        text = {
            Text(
                "כניסת שבת ומועדים היא אפליקציה פרטית ואינה קשורה לגוף ממשלתי. הזמנים מגיעים ממאגר המשרד לשירותי דת באתר data.gov.il.\n\n" +
                    "האפליקציה לא אוספת ולא משתפת מידע אישי, ואין בה פרסומות או מעקב. העיר וההגדרות נשמרות במכשיר, והעיר נשלחת לשעון שלכם.\n\n" +
                    "כדי להביא את הזמנים האפליקציה פונה ל־data.gov.il, ולחיצה על פרשה פותחת את ויקיפדיה בדפדפן.",
                Modifier.verticalScroll(rememberScrollState()),
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("סגירה") } },
    )
}
