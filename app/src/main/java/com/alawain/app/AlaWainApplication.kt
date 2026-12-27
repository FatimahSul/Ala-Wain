package com.alawain.app

import android.app.Application
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.settingsDataStore

class AlaWainApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Creates the app's shared objects once and hands them out. */
class AppContainer(application: Application) {
    val settingsRepository = SettingsRepository(application.settingsDataStore)
}
