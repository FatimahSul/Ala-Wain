package com.alawain.app

import android.app.Application
import androidx.room.Room
import com.alawain.app.data.AppDatabase
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.DataManager
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.data.settingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class AlaWainApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Creates the app's shared objects once and hands them out. */
class AppContainer(private val application: Application) {
    private val ownDatabase = open(AppDatabase.FILE_NAME)
    private val sampleDatabase = lazy { open(AppDatabase.SAMPLE_FILE_NAME) }

    val settingsRepository = SettingsRepository(application.settingsDataStore)

    private val currentDatabase: Flow<AppDatabase> = settingsRepository.settings
        .map { it.sampleData }
        .distinctUntilChanged()
        .map { isSample -> if (isSample) sampleDatabase.value else ownDatabase }

    val transactionRepository = TransactionRepository(currentDatabase.map { it.transactionDao() })
    val budgetRepository =
        BudgetRepository(currentDatabase.map { it.budgetDao() }, transactionRepository, settingsRepository)
    val dataManager = DataManager(ownDatabase, sampleDatabase, settingsRepository)

    private fun open(fileName: String): AppDatabase =
        Room.databaseBuilder(application, AppDatabase::class.java, fileName).build()
}
