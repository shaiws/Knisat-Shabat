package com.shaiws.shabbat

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.DayRecord
import com.shaiws.shabbat.core.Hebrew
import com.shaiws.shabbat.core.Periods
import com.shaiws.shabbat.core.samePeriod
import com.shaiws.shabbat.ui.AboutDialog
import com.shaiws.shabbat.ui.CityDialog
import com.shaiws.shabbat.ui.DatesFilter
import com.shaiws.shabbat.ui.DatesScreen
import com.shaiws.shabbat.ui.HomeScreen
import com.shaiws.shabbat.ui.MinutesDialog
import com.shaiws.shabbat.ui.SettingsScreen
import com.shaiws.shabbat.ui.SettingsState
import com.shaiws.shabbat.ui.ShabbatTheme
import com.shaiws.shabbat.ui.datesList
import java.time.Instant
import java.time.ZoneOffset

private enum class Screen { HOME, DATES, SETTINGS }

class MainActivity : ComponentActivity() {
    private val model: MainViewModel by viewModels()
    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent {
            ShabbatTheme(dark = isSystemInDarkTheme()) {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()) { App() }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Either may have changed while the user was in system settings or the watch's store.
        model.checkPermissions()
        model.checkWatch()
    }

    private fun allowExactAlarms() {
        if (Build.VERSION.SDK_INT < 31) return
        try {
            startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
        } catch (_: ActivityNotFoundException) {
        }
    }

    /** Opens the Hebrew Wikipedia page about the week's parasha. Holidays open their own page. */
    private fun about(record: DayRecord) {
        val page = record.title.replace(' ', '_')
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://he.wikipedia.org/wiki/" + Uri.encode(page))))
        } catch (_: ActivityNotFoundException) {
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun App() {
        val state by model.state.collectAsStateWithLifecycle()
        var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
        var cityDialog by rememberSaveable { mutableStateOf(!model.cityChosen) }
        var minutesDialog by rememberSaveable { mutableStateOf(false) }
        var aboutDialog by rememberSaveable { mutableStateOf(false) }
        var datePicker by rememberSaveable { mutableStateOf(false) }
        var filter by rememberSaveable { mutableStateOf(DatesFilter.ALL) }
        var jumpTo by rememberSaveable { mutableStateOf<Long?>(null) }
        val home = state.home

        BackHandler(screen != Screen.HOME) { screen = Screen.HOME }

        when (screen) {
            Screen.HOME -> HomeScreen(
                home,
                onCityMenu = { cityDialog = true },
                onCity = model::setCity,
                onDates = { screen = Screen.DATES },
                onSettings = { screen = Screen.SETTINGS },
                onParasha = ::about,
                onRetry = model::refresh,
            )
            Screen.DATES -> {
                val list = datesList(home.records, home.city, filter, home.now)
                val listState = rememberLazyListState()
                LaunchedEffect(jumpTo, filter) {
                    val day = jumpTo ?: return@LaunchedEffect
                    val index = list.indexOfFirst { it.end.toLocalDate().toEpochDay() >= day }
                    if (index >= 0) listState.animateScrollToItem(index)
                    jumpTo = null
                }
                DatesScreen(list, home.city, filter, onFilter = { filter = it }, onBack = { screen = Screen.HOME },
                    onPickDate = { datePicker = true }, onItem = ::about, listState = listState)
            }
            Screen.SETTINGS -> SettingsScreen(
                SettingsState(home.city, state.prefs, state.toWatch, state.updated, state.exactAllowed, state.watchInstalled),
                onBack = { screen = Screen.HOME },
                onPrefs = model::setPrefs,
                onMinutes = { minutesDialog = true },
                onCity = { cityDialog = true },
                onToWatch = model::setToWatch,
                onRefresh = model::refresh,
                onInstallWatch = { WatchStore.open(this) { model.checkWatch() } },
                onAllowExact = ::allowExactAlarms,
                onAbout = { aboutDialog = true },
            )
        }

        if (cityDialog) {
            val periods = Periods.build(home.records, home.city)
            val current = Periods.status(periods, home.now)?.period
            val times = City.entries.mapNotNull { c ->
                current?.let { samePeriod(home.records, c, it) }?.let {
                    c to "${Hebrew.time(it.start.toLocalTime())} – ${Hebrew.time(it.end.toLocalTime())}"
                }
            }.toMap()
            CityDialog(home.city, times, onPick = { model.setCity(it); cityDialog = false }, onDismiss = { cityDialog = false })
        }
        if (aboutDialog) AboutDialog { aboutDialog = false }
        if (minutesDialog) {
            MinutesDialog(state.prefs.minutesBefore,
                onPick = { model.setPrefs(state.prefs.copy(minutesBefore = it)); minutesDialog = false },
                onDismiss = { minutesDialog = false })
        }
        if (datePicker) {
            val picker = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { datePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        jumpTo = picker.selectedDateMillis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay() }
                        datePicker = false
                    }) { Text("אישור") }
                },
                dismissButton = { TextButton(onClick = { datePicker = false }) { Text("ביטול") } },
            ) { DatePicker(picker) }
        }
    }
}
