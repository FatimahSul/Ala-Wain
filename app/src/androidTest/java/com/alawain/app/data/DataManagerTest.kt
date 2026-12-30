package com.alawain.app.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alawain.app.AlaWainApplication
import com.alawain.app.domain.BudgetChange
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Uses temporary databases, with the debug app's own settings. */
@RunWith(AndroidJUnit4::class)
class DataManagerTest {
    private val app =
        InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as AlaWainApplication
    private val settings = app.container.settingsRepository
    private val own = temporaryDatabase()
    private val sample = temporaryDatabase()
    private val data = DataManager(own, lazy { sample }, settings)
    private val today = LocalDate.of(2027, 1, 20)

    private fun temporaryDatabase() = Room.inMemoryDatabaseBuilder(app, AppDatabase::class.java).build()

    @After
    fun close() {
        runBlocking { settings.setSampleData(false) }
        own.close()
        sample.close()
    }

    private suspend fun AppDatabase.count() = transactionDao().observeLatest(1_000).first().size

    @Test
    fun sampleAndOwnDataNeverMix() = runBlocking {
        val mine = Transaction(
            type = Category.DINING.type, amountHalalas = 100, category = Category.DINING, date = today, createdAt = 0,
        )
        own.transactionDao().save(mine)
        data.showSample(emptyMap(), today)
        val size = sample.count()
        assertTrue(size > 100)
        assertEquals(1, own.count())
        assertTrue(settings.settings.first().sampleData)

        // Showing it again starts fresh instead of doubling it.
        sample.transactionDao().save(mine)
        data.showSample(emptyMap(), today)
        assertEquals(size, sample.count())

        data.deleteOwn()
        assertEquals(size, sample.count())
        assertEquals(0, own.count())
        data.showOwn()
        assertFalse(settings.settings.first().sampleData)
    }

    @Test
    fun deletingLeavesNoTransactionBudgetOrAlert() = runBlocking {
        own.budgetDao().insert(BudgetChange(BudgetChange.TOTAL, today, 100))
        own.budgetDao().rememberAlerts(listOf(SentAlert(today, BudgetChange.TOTAL, 80)))
        data.deleteOwn()
        assertEquals(emptyList<BudgetChange>(), own.budgetDao().observeAll().first())
        assertEquals(emptyList<SentAlert>(), own.budgetDao().sentAlerts(today))
    }
}
