package com.alawain.app.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.alawain.app.domain.Analytics
import com.alawain.app.domain.Category
import com.alawain.app.domain.Cycle
import com.alawain.app.domain.PaymentMethod
import com.alawain.app.domain.Period
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionFilter
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import kotlin.system.measureTimeMillis

/** Runs the real queries on a real, temporary database. */
@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private val database = Room
        .inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext, AppDatabase::class.java)
        .build()
    private val repository = TransactionRepository(database.transactionDao())
    private val today = LocalDate.of(2027, 1, 5)

    @After
    fun close() = database.close()

    private fun add(
        category: Category,
        halalas: Long,
        date: LocalDate = today,
        note: String = "",
        createdAt: Long = 0,
    ) = runBlocking {
        repository.save(
            Transaction(
                type = category.type,
                amountHalalas = halalas,
                category = category,
                date = date,
                note = note,
                createdAt = createdAt,
            ),
        )
    }

    private fun find(filter: TransactionFilter = TransactionFilter()): List<Transaction> =
        runBlocking { repository.observe(filter, today, cycleStartDay = 1).first() }

    private fun amounts(filter: TransactionFilter = TransactionFilter()) = find(filter).map { it.amountHalalas }

    /** The requirements ask for a home screen within a second with 5,000 transactions. This is its slow part. */
    @Test
    fun fiveThousandTransactionsAreReadAndSummedInUnderASecond() = runBlocking {
        val rows = List(5_000) {
            val category = Category.entries[it % Category.entries.size]
            Transaction(type = category.type, amountHalalas = 10_00, category = category, date = today.minusDays(it % 180L), createdAt = 0)
        }
        database.transactionDao().saveAll(rows)
        val cycle = Cycle.containing(today, 1)
        val time = measureTimeMillis {
            val first = repository.firstDate.first()!!
            val all = repository.observeBetween(Analytics.cyclesUpTo(cycle).last().start, cycle.end).first()
            Analytics.of(all, cycle, today, first, limitHalalas = 100_00)
            repository.observeLatest(5).first()
        }
        assertTrue("took $time ms", time < 1_000)
    }

    @Test
    fun everyFieldComesBackAsSaved() {
        val rent = Transaction(
            id = 3,
            type = TransactionType.EXPENSE,
            amountHalalas = 9_999_999_999,
            category = Category.HOUSING,
            date = LocalDate.of(1999, 12, 31),
            note = "إيجار يناير",
            paymentMethod = PaymentMethod.TRANSFER,
            isFixed = true,
            createdAt = 1_798_500_000_000,
        )
        runBlocking { repository.save(rent) }
        assertEquals(rent, runBlocking { repository.find(3) })
    }

    @Test
    fun newestDayComesFirstThenNewestInTheDay() {
        add(Category.DINING, 1, today.minusDays(1), createdAt = 9)
        add(Category.DINING, 2, today, createdAt = 1)
        add(Category.DINING, 3, today, createdAt = 2)
        assertEquals(listOf(3L, 2L, 1L), amounts())
    }

    @Test
    fun filtersWorkAloneAndTogether() {
        add(Category.SALARY, 1, createdAt = 4)
        add(Category.DINING, 2, createdAt = 3)
        add(Category.DINING, 3, LocalDate.of(2026, 12, 31), createdAt = 2)
        add(Category.SHOPPING, 4, LocalDate.of(2026, 11, 30), createdAt = 1)

        assertEquals(listOf(1L), amounts(TransactionFilter(type = TransactionType.INCOME)))
        assertEquals(listOf(2L, 3L), amounts(TransactionFilter(category = Category.DINING)))
        assertEquals(listOf(1L, 2L), amounts(TransactionFilter(period = Period.THIS_CYCLE)))
        assertEquals(listOf(3L), amounts(TransactionFilter(period = Period.LAST_CYCLE)))
        assertEquals(
            listOf(2L),
            amounts(TransactionFilter(category = Category.DINING, period = Period.THIS_CYCLE)),
        )
    }

    @Test
    fun homeGetsTheLatestAndTheFirstDate() = runBlocking {
        assertEquals(null, repository.firstDate.first())
        (1L..4L).forEach { add(Category.DINING, it, today.minusDays(it)) }
        assertEquals(listOf(1L, 2L, 3L), repository.observeLatest(3).first().map { it.amountHalalas })
        assertEquals(today.minusDays(4), repository.firstDate.first())
        assertEquals(
            listOf(2L, 3L),
            repository.observeBetween(today.minusDays(3), today.minusDays(2)).first().map { it.amountHalalas },
        )
    }

    @Test
    fun searchFindsPartOfANoteAndTakesSymbolsLiterally() {
        add(Category.DINING, 1, note = "غداء مع البنات", createdAt = 4)
        add(Category.SHOPPING, 2, note = "Coffee beans", createdAt = 3)
        add(Category.SHOPPING, 3, note = "خصم 50%", createdAt = 2)
        add(Category.SHOPPING, 4, createdAt = 1)

        assertEquals(listOf(1L), amounts(TransactionFilter(search = "البنات")))
        assertEquals(listOf(2L), amounts(TransactionFilter(search = " coffee ")))
        assertEquals(listOf(3L), amounts(TransactionFilter(search = "%")))
        assertEquals(emptyList<Long>(), amounts(TransactionFilter(search = "_")))
    }

    @Test
    fun undoPutsADeletedTransactionBackWhereItWas() {
        add(Category.DINING, 1, createdAt = 1)
        add(Category.DINING, 2, createdAt = 2)
        add(Category.DINING, 3, createdAt = 3)
        val before = find()

        runBlocking { repository.delete(before[1]) }
        assertEquals(listOf(3L, 1L), amounts())
        runBlocking { repository.save(before[1]) }
        assertEquals(before, find())
    }

    @Test
    fun savingAnExistingOneUpdatesIt() {
        add(Category.DINING, 1)
        runBlocking { repository.save(find().single().copy(amountHalalas = 5, category = Category.HEALTH)) }
        assertEquals(listOf(5L), amounts())
        assertEquals(Category.HEALTH, find().single().category)
    }
}
