package com.alawain.app.data

import com.alawain.app.FakeBudgetDao
import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class BudgetRepositoryTest {

    private val today = LocalDate.of(2027, 1, 5)
    private val cycle = Cycle.containing(today, 1)
    private val transactions = TransactionRepository(FakeTransactionDao())
    private val settings = SettingsRepository(FakePreferences())
    private val budgets = BudgetRepository(FakeBudgetDao(), transactions, settings)

    private suspend fun spend(riyals: Long, category: Category = Category.DINING, date: LocalDate = today): BudgetAlert? {
        val expense = Transaction(
            type = category.type,
            amountHalalas = riyals * 100,
            category = category,
            date = date,
            createdAt = 0,
        )
        transactions.save(expense)
        return budgets.alertAfter(expense, today)
    }

    @Test
    fun `80 and 100 percent are each announced once`() = runTest {
        budgets.setLimit(null, 10_000, cycle)
        assertNull(spend(79))
        assertEquals(80, spend(1)?.threshold)
        assertNull(spend(10))
        assertEquals(100, spend(10)?.threshold)
        assertNull(spend(500))
    }

    @Test
    fun `jumping over both gives one alert, not two`() = runTest {
        budgets.setLimit(null, 10_000, cycle)
        assertEquals(100, spend(150)?.threshold)
        assertNull(spend(1))
    }

    @Test
    fun `a second alert waits for the next expense`() = runTest {
        budgets.setLimit(null, 10_000, cycle)
        budgets.setLimit(Category.DINING, 5_000, cycle)
        assertEquals(Category.DINING, spend(85)?.line?.category)
        val next = spend(1)
        assertNull(next?.line?.category)
        assertEquals(80, next?.threshold)
    }

    @Test
    fun `a new budget may warn again`() = runTest {
        budgets.setLimit(null, 10_000, cycle)
        spend(90)
        budgets.setLimit(null, 20_000, cycle)
        assertNull(spend(10))
        assertEquals(80, spend(60)?.threshold)
    }

    @Test
    fun `income, old expenses and switched off alerts stay quiet`() = runTest {
        budgets.setLimit(null, 10_000, cycle)
        assertNull(spend(5_000, Category.SALARY))
        assertNull(spend(5_000, date = cycle.start.minusDays(1)))
        settings.setBudgetAlerts(false)
        assertNull(spend(5_000))
    }

    @Test
    fun `the newest choice wins after the start day moves back`() = runTest {
        budgets.setLimit(null, 10_000, Cycle.containing(today, 27))
        val moved = Cycle.containing(today, 10)
        budgets.setLimit(null, 30_000, moved)
        assertEquals(30_000L, budgets.observeLimits(moved).first()[null])
        assertEquals(30_000L, budgets.observeLimits(Cycle.containing(today, 1)).first()[null])
    }
}
