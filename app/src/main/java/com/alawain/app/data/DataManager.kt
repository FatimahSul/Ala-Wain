package com.alawain.app.data

import androidx.room.withTransaction
import com.alawain.app.domain.BudgetChange
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.SampleData
import com.alawain.app.domain.SampleNote
import kotlinx.coroutines.flow.first
import java.time.LocalDate

/**
 * Handles all the data at once. Sample data lives in a database file of its own,
 * so trying it can't touch what the user recorded.
 */
class DataManager(
    private val own: AppDatabase,
    private val sample: Lazy<AppDatabase>,
    private val settings: SettingsRepository,
) {

    /** Fills the sample database first and shows it last, so a failure leaves the user where they were. */
    suspend fun showSample(notes: Map<SampleNote, String>, today: LocalDate = LocalDate.now()) {
        val cycle = Cycle.containing(today, settings.settings.first().cycleStartDay)
        val from = SampleData.firstDay(cycle)
        sample.value.run {
            withTransaction {
                empty()
                transactionDao().saveAll(SampleData.transactions(cycle, today, notes))
                budgetDao().insert(BudgetChange(BudgetChange.TOTAL, from, SampleData.BUDGET_HALALAS))
                budgetDao().insert(BudgetChange(Category.DINING.name, from, SampleData.DINING_LIMIT_HALALAS))
            }
        }
        settings.setSampleData(true)
    }

    /** Whatever was added to the sample goes with it, the next time it is shown. */
    suspend fun showOwn() = settings.setSampleData(false)

    /** Deletes what the user recorded: all of it or, if something fails, none of it. Settings stay. */
    suspend fun deleteOwn() = own.withTransaction { own.empty() }

    private suspend fun AppDatabase.empty() {
        transactionDao().deleteAll()
        budgetDao().deleteAllBudgets()
        budgetDao().deleteAllAlerts()
    }
}
