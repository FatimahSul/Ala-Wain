package com.alawain.app.ui.entry

import android.database.SQLException
import androidx.lifecycle.SavedStateHandle
import com.alawain.app.FakeTransactionDao
import com.alawain.app.MainDispatcherRule
import com.alawain.app.data.TransactionRepository
import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.BudgetLine
import com.alawain.app.domain.Category
import com.alawain.app.domain.PaymentMethod
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class EntryViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val today = LocalDate.of(2027, 1, 5)
    private val dao = FakeTransactionDao()
    private val lunch = Transaction(
        id = 7,
        type = TransactionType.EXPENSE,
        amountHalalas = 4550,
        category = Category.DINING,
        date = today.minusDays(2),
        note = "lunch",
        paymentMethod = PaymentMethod.CASH,
        createdAt = 111,
    )

    private fun viewModel(id: Long = EntryViewModel.NEW, saved: SavedStateHandle = SavedStateHandle()) =
        EntryViewModel(id, TransactionRepository(dao), saved, today, now = { 999 })

    @Test
    fun `an amount and a category are enough to save`() {
        val model = viewModel()
        model.edit { it.copy(amount = "45").withCategory(Category.DINING) }
        model.save()

        val saved = dao.rows.value.single()
        assertEquals(4500, saved.amountHalalas)
        assertEquals(today, saved.date)
        assertEquals(999, saved.createdAt)
        assertFalse(saved.isFixed)
        assertEquals(EntryResult.Saved(), model.state.value.finished)
    }

    @Test
    fun `missing parts are named and nothing is saved`() {
        val model = viewModel()
        model.edit { it.copy(amount = "0") }
        assertEquals(emptySet<EntryProblem>(), model.state.value.problems)

        model.save()
        assertEquals(setOf(EntryProblem.AMOUNT, EntryProblem.CATEGORY), model.state.value.problems)
        assertTrue(dao.rows.value.isEmpty())

        model.edit { it.copy(amount = "10") }
        assertEquals(setOf(EntryProblem.CATEGORY), model.state.value.problems)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `a double tap saves once`() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val model = viewModel()
        model.edit { it.copy(amount = "45").withCategory(Category.DINING) }
        model.save()
        model.save()
        advanceUntilIdle()
        model.save()
        advanceUntilIdle()
        assertEquals(1, dao.saveCount)
    }

    @Test
    fun `a failed save keeps what was typed and allows another try`() {
        val model = viewModel()
        model.edit { it.copy(amount = "45").withCategory(Category.DINING) }
        dao.isBroken = true
        model.save()
        assertEquals(EntryFailure.SAVE, model.state.value.failure)
        assertEquals("45", model.state.value.form.amount)
        assertNull(model.state.value.finished)

        dao.isBroken = false
        model.save()
        assertEquals(EntryResult.Saved(), model.state.value.finished)
    }

    @Test
    fun `an expense that reaches a limit brings its alert along`() {
        val alert = BudgetAlert(BudgetLine(null, 5000, 4500), 80)
        val model = EntryViewModel(EntryViewModel.NEW, TransactionRepository(dao), SavedStateHandle(), today) { alert }
        model.edit { it.copy(amount = "45").withCategory(Category.DINING) }
        model.save()
        assertEquals(EntryResult.Saved(alert), model.state.value.finished)
    }

    @Test
    fun `a broken alert check never looks like a failed save`() {
        val model = EntryViewModel(EntryViewModel.NEW, TransactionRepository(dao), SavedStateHandle(), today) {
            throw SQLException("disk full")
        }
        model.edit { it.copy(amount = "45").withCategory(Category.DINING) }
        model.save()
        assertEquals(EntryResult.Saved(), model.state.value.finished)
        assertEquals(1, dao.saveCount)
    }

    @Test
    fun `editing keeps the same row and its place in the day`() {
        dao.rows.value = listOf(lunch)
        val model = viewModel(id = 7)
        assertEquals("45.50", model.state.value.form.amount)

        model.edit { it.copy(amount = "50") }
        model.save()
        assertEquals(listOf(lunch.copy(amountHalalas = 5000)), dao.rows.value)
    }

    @Test
    fun `delete hands back the transaction so it can be undone`() {
        dao.rows.value = listOf(lunch)
        val model = viewModel(id = 7)
        model.delete()
        assertTrue(dao.rows.value.isEmpty())
        assertEquals(EntryResult.Deleted(lunch), model.state.value.finished)
    }

    @Test
    fun `opening a transaction that is gone closes the screen`() {
        assertEquals(EntryResult.Missing, viewModel(id = 42).state.value.finished)
    }

    @Test
    fun `unsaved changes survive Android closing the app`() {
        dao.rows.value = listOf(lunch)
        val handle = SavedStateHandle()
        viewModel(id = 7, saved = handle).edit { it.copy(amount = "60") }

        val restored = viewModel(id = 7, saved = handle)
        assertEquals("60", restored.state.value.form.amount)
        assertFalse(restored.state.value.isLoading)
    }

    @Test
    fun `rent and bills start as fixed unless the user decided`() {
        val form = EntryForm(date = today)
        assertTrue(form.withCategory(Category.HOUSING).isFixed)
        assertFalse(form.withCategory(Category.HOUSING).withCategory(Category.DINING).isFixed)
        assertFalse(form.copy(isFixed = false, fixedChosenByUser = true).withCategory(Category.BILLS).isFixed)
    }

    @Test
    fun `switching to income drops what only expenses have`() {
        val income = EntryForm(date = today, amount = "7000", paymentMethod = PaymentMethod.MADA)
            .withCategory(Category.HOUSING)
            .withType(TransactionType.INCOME)
        assertNull(income.category)
        assertEquals("7000", income.amount)

        val saved = income.withCategory(Category.SALARY).toTransaction(id = 0, createdAt = 0)
        assertNull(saved?.paymentMethod)
        assertEquals(false, saved?.isFixed)
    }
}
