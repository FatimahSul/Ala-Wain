package com.alawain.app.ui.list

import com.alawain.app.FakePreferences
import com.alawain.app.FakeTransactionDao
import com.alawain.app.MainDispatcherRule
import com.alawain.app.data.SettingsRepository
import com.alawain.app.data.TransactionRepository
import com.alawain.app.data.containsPattern
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class ListViewModelTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `tells an empty app from a search with no result`() = runTest {
        val dao = FakeTransactionDao()
        val model = ListViewModel(TransactionRepository(dao), SettingsRepository(FakePreferences())) { LocalDate.of(2027, 1, 5) }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.content.collect {} }
        assertEquals(ListContent.Empty, model.content.value)

        dao.save(
            Transaction(
                type = TransactionType.EXPENSE,
                amountHalalas = 100,
                category = Category.DINING,
                date = LocalDate.of(2027, 1, 5),
                note = "lunch",
                createdAt = 0,
            ),
        )
        assertTrue(model.content.value is ListContent.Days)

        model.changeFilter { it.copy(search = "rent") }
        assertEquals(ListContent.NoMatch, model.content.value)

        model.clearFilters()
        assertTrue(model.content.value is ListContent.Days)
    }

    @Test
    fun `search treats percent and underscore as ordinary characters`() {
        assertEquals("%50\\%%", containsPattern(" 50% "))
        assertEquals("%a\\_b%", containsPattern("a_b"))
        assertNull(containsPattern("   "))
    }
}
