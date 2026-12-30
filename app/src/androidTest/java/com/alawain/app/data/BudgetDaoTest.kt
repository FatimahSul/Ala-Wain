package com.alawain.app.data

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alawain.app.domain.BudgetChange
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BudgetDaoTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val migrations = MigrationTestHelper(instrumentation, AppDatabase::class.java)

    @Test
    fun updatingTheAppKeepsEveryTransaction() {
        migrations.createDatabase(OLD_DATABASE, 1).use { old ->
            old.execSQL(
                "INSERT INTO transactions VALUES " +
                    "(5, 'EXPENSE', 4550, 'DINING', 20823, 'غداء', 'MADA', 0, 111), " +
                    "(6, 'INCOME', 700000, 'SALARY', 20814, '', NULL, 0, 222)",
            )
        }
        migrations.runMigrationsAndValidate(OLD_DATABASE, 2, true).use { updated ->
            updated.query("SELECT id, amountHalalas, note FROM transactions ORDER BY id").use { rows ->
                assertEquals(2, rows.count)
                rows.moveToFirst()
                assertEquals(4550, rows.getLong(1))
                assertEquals("غداء", rows.getString(2))
            }
        }
    }

    @Test
    fun aNewLimitReplacesLaterOnesAndForgetsTheirAlerts() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(instrumentation.targetContext, AppDatabase::class.java).build()
        val dao = database.budgetDao()
        val day = LocalDate.of(2027, 1, 1)
        dao.replaceFrom(BudgetChange("TOTAL", day.minusMonths(1), 100))
        dao.replaceFrom(BudgetChange("TOTAL", day.plusDays(9), 200))
        dao.replaceFrom(BudgetChange("DINING", day, 300))
        dao.rememberAlerts(listOf(SentAlert(day, "TOTAL", 80), SentAlert(day, "DINING", 80)))
        dao.rememberAlerts(listOf(SentAlert(day, "DINING", 80)))

        dao.replaceFrom(BudgetChange("TOTAL", day, null))
        assertEquals(
            setOf(
                BudgetChange("TOTAL", day.minusMonths(1), 100),
                BudgetChange("TOTAL", day, null),
                BudgetChange("DINING", day, 300),
            ),
            dao.observeAll().first().toSet(),
        )
        assertEquals(listOf(SentAlert(day, "DINING", 80)), dao.sentAlerts(day))
        database.close()
    }

    private companion object {
        const val OLD_DATABASE = "migration-test.db"
    }
}
