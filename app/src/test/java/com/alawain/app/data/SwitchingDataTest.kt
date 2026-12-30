package com.alawain.app.data

import com.alawain.app.FakeBudgetDao
import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.Transaction
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SwitchingDataTest {
    private val day = LocalDate.of(2027, 1, 5)
    private val cycle = Cycle.containing(day, 1)
    private val expense =
        Transaction(type = Category.DINING.type, amountHalalas = 100, category = Category.DINING, date = day, createdAt = 0)

    @Test
    fun `lists and saves follow the database in use`() = runTest {
        val own = FakeTransactionDao()
        val sample = FakeTransactionDao()
        val current = MutableStateFlow(own)
        val repository = TransactionRepository(current)
        val seen = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observeBetween(day, day).collect { seen += it.size }
        }
        repository.save(expense)
        current.value = sample
        repository.save(expense)
        repository.save(expense)
        current.value = own
        assertEquals(listOf(0, 1, 0, 1, 2, 1), seen)
        assertEquals(2, sample.rows.value.size)
    }

    @Test
    fun `limits follow the database in use`() = runTest {
        val own = FakeBudgetDao()
        val sample = FakeBudgetDao()
        val current = MutableStateFlow(own)
        val budgets = BudgetRepository(current, TransactionRepository(FakeTransactionDao()), SettingsRepository(FakePreferences()))
        budgets.setLimit(null, 500, cycle)
        current.value = sample
        assertEquals(emptyMap<Category?, Long>(), budgets.observeLimits(cycle).first())
        current.value = own
        assertEquals(500L, budgets.observeLimits(cycle).first()[null])
    }
}
