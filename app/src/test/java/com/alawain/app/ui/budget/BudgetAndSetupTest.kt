package com.alawain.app.ui.budget

import com.alawain.app.FakeBudgetDao
import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.MainDispatcherRule
import com.alawain.app.data.BudgetRepository
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import com.alawain.app.ui.setup.SetupViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetAndSetupTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2027, 1, 5)
    private val dao = FakeTransactionDao()
    private val transactions = TransactionRepository(dao)
    private val settings = SettingsRepository(FakePreferences())
    private val budgets = BudgetRepository(FakeBudgetDao(), transactions, settings)
    private val model by lazy { BudgetViewModel(transactions, budgets, settings) { today } }

    private fun expense(category: Category, riyals: Long) = Transaction(
        type = category.type,
        amountHalalas = riyals * 100,
        category = category,
        date = today,
        createdAt = 0,
    )

    @Test
    fun `limits are listed fullest first and can be removed`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        assertNull(model.state.value?.totalHalalas)
        dao.save(expense(Category.DINING, 42))
        dao.save(expense(Category.OTHER, 12))

        model.setLimit(null, 100_00)
        model.setLimit(Category.DINING, 50_00)
        model.setLimit(Category.OTHER, 10_00)
        model.setLimit(Category.HEALTH, 10_00)
        val state = model.state.value!!
        assertEquals(100_00L, state.totalHalalas)
        assertEquals(listOf(Category.OTHER, Category.DINING, Category.HEALTH), state.categories.map { it.category })
        assertEquals(listOf(120, 84, 0), state.categories.map { it.percent })

        model.setLimit(Category.OTHER, null)
        assertEquals(2, model.state.value!!.categories.size)
    }

    @Test
    fun `setup saves the answers for the cycle the user chose`() = runTest {
        SetupViewModel(settings, budgets) { today }.finish(startDay = 27, budgetHalalas = 400_000)
        val saved = settings.settings.first()
        assertTrue(saved.setupDone)
        assertEquals(27, saved.cycleStartDay)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.state.collect {} }
        assertEquals(400_000L, model.state.value?.totalHalalas)
        assertEquals(LocalDate.of(2026, 12, 27), model.state.value?.summary?.cycle?.start)
    }
}
