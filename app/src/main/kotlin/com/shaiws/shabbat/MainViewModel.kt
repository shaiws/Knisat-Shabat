package com.shaiws.shabbat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shaiws.shabbat.core.City
import com.shaiws.shabbat.core.ISRAEL
import com.shaiws.shabbat.core.ReminderPrefs
import com.shaiws.shabbat.ui.HomeState
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AppState(
    val home: HomeState,
    val prefs: ReminderPrefs,
    val toWatch: Boolean,
    val updated: String,
    val exactAllowed: Boolean = true,
    val watchInstalled: Boolean = false,
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    private val repo = repository(app)
    private val _state = MutableStateFlow(
        AppState(HomeState(store.city, repo.cached(), Instant.now()), store.reminders, store.toWatch, updatedText())
    )
    val state = _state.asStateFlow()
    val cityChosen: Boolean get() = store.cityChosen

    init {
        viewModelScope.launch {
            while (true) {
                delay(5_000)
                _state.update { it.copy(home = it.home.copy(now = Instant.now())) }
            }
        }
        RefreshWorker.schedule(app)
        if (repo.isStale()) refresh() else changed()
    }

    fun checkPermissions() {
        val allowed = Alarms.exactAllowed(getApplication())
        if (allowed != _state.value.exactAllowed) {
            _state.update { it.copy(exactAllowed = allowed) }
            changed()
        }
    }

    fun checkWatch() = WatchStore.installed(getApplication()) { yes -> _state.update { it.copy(watchInstalled = yes) } }

    fun refresh() {
        if (_state.value.home.loading) return
        _state.update { it.copy(home = it.home.copy(loading = true, error = false)) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { repo.refresh() } }
            _state.update {
                it.copy(
                    home = it.home.copy(records = result.getOrDefault(it.home.records), loading = false, error = result.isFailure),
                    updated = if (result.isFailure) "העדכון נכשל, לחצו לנסות שוב" else updatedText(),
                )
            }
            if (result.isSuccess) changed()
        }
    }

    fun setCity(city: City) {
        store.city = city
        _state.update { it.copy(home = it.home.copy(city = city)) }
        changed()
    }

    fun setPrefs(prefs: ReminderPrefs) {
        store.reminders = prefs
        _state.update { it.copy(prefs = prefs) }
        changed()
    }

    fun setToWatch(on: Boolean) {
        store.toWatch = on
        _state.update { it.copy(toWatch = on) }
    }

    private fun changed() {
        viewModelScope.launch(Dispatchers.IO) { applyChanges(getApplication()) }
    }

    private fun updatedText(): String {
        val file = java.io.File(getApplication<Application>().filesDir, "times.json")
        if (!file.exists()) return "עוד לא עודכן"
        val t = Instant.ofEpochMilli(file.lastModified()).atZone(ISRAEL)
        val day = if (t.toLocalDate() == LocalDate.now(ISRAEL)) "היום" else "ב־${t.dayOfMonth}.${t.monthValue}"
        return "עודכן $day ב־%02d:%02d".format(t.hour, t.minute)
    }
}
