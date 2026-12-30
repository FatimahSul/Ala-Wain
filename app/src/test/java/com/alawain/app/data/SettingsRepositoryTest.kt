package com.alawain.app.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "settings.preferences_pb") }

    private fun TestScope.openStore(job: Job) =
        PreferenceDataStoreFactory.create(scope = CoroutineScope(coroutineContext + job)) { file }

    @Test
    fun `first launch uses the sea theme and follows the phone`() = runTest {
        val job = Job()
        val repository = SettingsRepository(openStore(job))
        assertEquals(AppSettings(ThemeName.SEA, Appearance.SYSTEM, cycleStartDay = 1), repository.settings.first())
        job.cancelAndJoin()
    }

    @Test
    fun `choices survive closing and reopening the app`() = runTest {
        val firstRun = Job()
        SettingsRepository(openStore(firstRun)).run {
            setTheme(ThemeName.PINK)
            setAppearance(Appearance.DARK)
            setCycleStartDay(27)
            setBudgetAlerts(false)
            setSetupDone(true)
        }
        firstRun.cancelAndJoin()

        val secondRun = Job()
        val reopened = SettingsRepository(openStore(secondRun))
        assertEquals(AppSettings(ThemeName.PINK, Appearance.DARK, cycleStartDay = 27, budgetAlerts = false, setupDone = true), reopened.settings.first())
        secondRun.cancelAndJoin()
    }

    @Test
    fun `saved values this version can't use fall back to the defaults`() = runTest {
        val job = Job()
        val store = openStore(job)
        store.edit { it[stringPreferencesKey("theme")] = "NEON" }
        store.edit { it[intPreferencesKey("cycle_start_day")] = 31 }
        assertEquals(AppSettings(), SettingsRepository(store).settings.first())
        job.cancelAndJoin()
    }
}
