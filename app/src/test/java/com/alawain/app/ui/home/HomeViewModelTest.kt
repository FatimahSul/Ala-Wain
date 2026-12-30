package com.alawain.app.ui.home

import com.alawain.app.FakeBudgetDao
import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.MainDispatcherRule
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2027, 1, 5)
    private val dao = FakeTransactionDao()
    private val settings = SettingsRepository(FakePreferences())

    // Created by the first test line that uses it, once the rule above is in place.
    private val transactions = TransactionRepository(dao)
    private val budgets = BudgetRepository(FakeBudgetDao(), transactions, settings)
    private val model by lazy { HomeViewModel(transactions, budgets, settings) { today } }

    private fun expense(riyals: Long, date: LocalDate) = Transaction(
        type = Category.DINING.type,
        amountHalalas = riyals * 100,
        category = Category.DINING,
        date = date,
        createdAt = 0,
    )

    @Test
    fun `moving the start day moves transactions between cycles without touching them`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        assertTrue(model.state.value is HomeUiState.Empty)

        dao.save(expense(100, LocalDate.of(2026, 12, 28)))
        dao.save(expense(50, today))
        val rows = dao.rows.value
        assertEquals(5_000, (model.state.value as HomeUiState.Ready).summary.spentHalalas)

        settings.setCycleStartDay(27)
        assertEquals(15_000, (model.state.value as HomeUiState.Ready).summary.spentHalalas)
        assertEquals(rows, dao.rows.value)
    }

    @Test
    fun `shows the five latest, even from older cycles`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        (1L..7L).forEach { dao.save(expense(it, today.minusMonths(it))) }
        val ready = model.state.value as HomeUiState.Ready
        assertEquals(listOf(100L, 200L, 300L, 400L, 500L), ready.latest.map { it.amountHalalas })
        assertTrue(ready.summary.shares.isEmpty())
    }
}
