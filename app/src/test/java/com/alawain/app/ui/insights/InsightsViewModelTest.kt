package com.alawain.app.ui.insights

import com.alawain.app.FakeBudgetDao
import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.MainDispatcherRule
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.Insight
import com.alawain.app.domain.Transaction
import com.alawain.app.ui.home.HomeUiState
import com.alawain.app.ui.home.HomeViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2026, 11, 10)
    private val dao = FakeTransactionDao()
    private val settings = SettingsRepository(FakePreferences())
    private val transactions = TransactionRepository(dao)
    private val budgets = BudgetRepository(FakeBudgetDao(), transactions, settings)

    // Created by the first test line that uses them, once the rule above is in place.
    private val model by lazy { InsightsViewModel(transactions, budgets, settings) { today } }
    private val home by lazy { HomeViewModel(transactions, budgets, settings) { today } }

    private val analytics get() = (model.state.value as InsightsUiState.Ready).analytics

    private fun expense(riyals: Long, date: LocalDate) = Transaction(
        type = Category.DINING.type,
        amountHalalas = riyals * 100,
        category = Category.DINING,
        date = date,
        createdAt = 0,
    )

    @Test
    fun `follows new transactions, the budget and the start day`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        assertTrue(model.state.value is InsightsUiState.Empty)

        // Six cycles back counts, one more does not.
        dao.save(expense(5, LocalDate.of(2026, 5, 31)))
        dao.save(expense(7, LocalDate.of(2026, 6, 1)))
        dao.save(expense(1000, LocalDate.of(2026, 11, 5)))
        assertEquals(listOf(7_00L, 0L, 0L, 0L, 0L, 1000_00L), analytics.cycles.map { it.halalas })
        assertTrue(analytics.insights.isEmpty())

        budgets.setLimit(null, 2000_00, Cycle.containing(today, 1))
        assertEquals(listOf(Insight.Overspending(1000_00, 50_00)), analytics.insights)

        settings.setCycleStartDay(8)
        assertEquals(0, analytics.summary.spentHalalas)
        assertEquals(3, analytics.days.size)
    }

    @Test
    fun `home shows the first insight of the analytics screen`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { home.state.collect {} }
        dao.save(expense(350, LocalDate.of(2026, 10, 1)))
        repeat(5) { dao.save(expense(100, LocalDate.of(2026, 11, 1))) }
        assertEquals(2, analytics.insights.size)
        assertEquals(analytics.insights.first(), (home.state.value as HomeUiState.Ready).insight)
    }
}
