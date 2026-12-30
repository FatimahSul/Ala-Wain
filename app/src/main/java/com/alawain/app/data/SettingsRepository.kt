package com.alawain.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alawain.app.domain.Cycle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
    // A damaged settings file falls back to the defaults instead of crashing the app.
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class SettingsRepository(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<AppSettings> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { saved ->
            val defaults = AppSettings()
            AppSettings(
                theme = enumOrDefault(saved[THEME], defaults.theme),
                appearance = enumOrDefault(saved[APPEARANCE], defaults.appearance),
                cycleStartDay = saved[CYCLE_START_DAY]?.takeIf { it in Cycle.START_DAYS } ?: defaults.cycleStartDay,
                budgetAlerts = saved[BUDGET_ALERTS] ?: defaults.budgetAlerts,
                setupDone = saved[SETUP_DONE] ?: defaults.setupDone,
                sampleData = saved[SAMPLE_DATA] ?: defaults.sampleData,
            )
        }

    suspend fun setTheme(theme: ThemeName) {
        dataStore.edit { it[THEME] = theme.name }
    }

    suspend fun setAppearance(appearance: Appearance) {
        dataStore.edit { it[APPEARANCE] = appearance.name }
    }

    suspend fun setCycleStartDay(day: Int) {
        require(day in Cycle.START_DAYS)
        dataStore.edit { it[CYCLE_START_DAY] = day }
    }

    suspend fun setBudgetAlerts(on: Boolean) {
        dataStore.edit { it[BUDGET_ALERTS] = on }
    }

    suspend fun setSetupDone(done: Boolean) {
        dataStore.edit { it[SETUP_DONE] = done }
    }

    suspend fun setSampleData(on: Boolean) {
        dataStore.edit { it[SAMPLE_DATA] = on }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val APPEARANCE = stringPreferencesKey("appearance")
        val CYCLE_START_DAY = intPreferencesKey("cycle_start_day")
        val BUDGET_ALERTS = booleanPreferencesKey("budget_alerts")
        val SETUP_DONE = booleanPreferencesKey("setup_done")
        val SAMPLE_DATA = booleanPreferencesKey("sample_data")
    }
}

/** A name that a different app version saved, and this one doesn't know, becomes the default. */
private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default
