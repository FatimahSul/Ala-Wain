package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CycleSummaryTest {

    private val today = LocalDate.of(2027, 1, 5)
    private val cycle = Cycle.containing(today, 27)
    private val previous = cycle.previous

    private fun of(category: Category, riyals: Long, date: LocalDate) = Transaction(
        type = category.type,
        amountHalalas = riyals * 100,
        category = category,
        date = date,
        createdAt = 0,
    )

    private fun summary(vararg transactions: Transaction, first: LocalDate? = transactions.minOfOrNull { it.date }) =
        CycleSummary.of(transactions.toList(), cycle, today, first)

    @Test
    fun `adds up the example from the design`() {
        val result = summary(
            of(Category.SALARY, 7000, cycle.start),
            of(Category.HOUSING, 1500, cycle.start),
            of(Category.DINING, 400, today),
            of(Category.DINING, 20, cycle.start),
            of(Category.SHOPPING, 280, today),
            of(Category.TRANSPORT, 180, today),
            of(Category.OTHER, 120, today),
        )
        assertEquals(250_000, result.spentHalalas)
        assertEquals(700_000, result.incomeHalalas)
        assertEquals(10, result.dayNumber)
        assertEquals(
            listOf(Category.HOUSING, Category.DINING, Category.SHOPPING, Category.TRANSPORT, Category.OTHER),
            result.shares.map { it.category },
        )
        assertEquals(listOf(60, 17, 11, 7, 5), result.shares.map { it.percent })
    }

    @Test
    fun `small categories are joined and nothing is lost`() {
        val expenses = Category.of(TransactionType.EXPENSE).mapIndexed { i, c -> of(c, 100L - i, today) }
        val result = summary(*expenses.toTypedArray())
        assertEquals(CycleSummary.MAX_SHARES, result.shares.size)
        assertNull(result.shares.last().category)
        assertEquals(result.spentHalalas, result.shares.sumOf { it.halalas })
    }

    @Test
    fun `compares the same number of days only`() {
        val result = summary(
            of(Category.DINING, 2700, previous.start),
            of(Category.HOUSING, 5000, previous.start.plusDays(10)),
            of(Category.DINING, 2500, today),
        )
        assertEquals(-7, result.changePercent)
        assertEquals(250_000, result.spentHalalas)
    }

    @Test
    fun `makes no comparison it cannot stand behind`() {
        val now = of(Category.DINING, 100, today)
        assertNull("only this cycle", summary(now).changePercent)
        val late = of(Category.DINING, 100, previous.start.plusDays(3))
        assertNull("started on day 4", summary(late, now).changePercent)
        val inTime = of(Category.DINING, 100, previous.start.plusDays(2))
        assertEquals("started on day 3", 0, summary(inTime, now).changePercent)
        val income = of(Category.SALARY, 100, previous.start)
        assertNull("nothing spent before", summary(income, now).changePercent)
    }

    @Test
    fun `a longer cycle is compared with all of a shorter one`() {
        val end = LocalDate.of(2027, 3, 31)
        val march = Cycle.containing(end, 1)
        val february = of(Category.DINING, 100, LocalDate.of(2027, 2, 28))
        val first = LocalDate.of(2027, 1, 1)
        val result = CycleSummary.of(listOf(february, of(Category.DINING, 150, end)), march, end, first)
        assertEquals(50, result.changePercent)
    }

    @Test
    fun `100 percent is only for a single category`() {
        val rent = of(Category.HOUSING, 1_000_000, today)
        assertEquals(100, summary(rent).shares.single().percent)
        assertEquals(99, summary(rent, of(Category.DINING, 1, today)).shares.first().percent)
    }

    @Test
    fun `an empty cycle has no blocks`() {
        val result = summary(first = LocalDate.of(2020, 1, 1))
        assertTrue(result.shares.isEmpty())
        assertEquals(0, result.spentHalalas)
    }
}
