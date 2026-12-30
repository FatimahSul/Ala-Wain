package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TransactionFilterTest {

    @Test
    fun `periods follow the user's own cycle`() {
        val today = LocalDate.of(2027, 1, 5)
        assertEquals(LocalDate.of(2026, 12, 27), Period.THIS_CYCLE.cycle(today, 27)?.start)
        assertEquals(LocalDate.of(2026, 12, 26), Period.LAST_CYCLE.cycle(today, 27)?.end)
        assertNull(Period.ALL.cycle(today, 27))
    }

    @Test
    fun `changing the type drops a category that no longer fits`() {
        val dining = TransactionFilter(category = Category.DINING)
        assertNull(dining.withType(TransactionType.INCOME).category)
        assertEquals(Category.DINING, dining.withType(TransactionType.EXPENSE).category)
        assertEquals(Category.DINING, dining.withType(null).category)
    }

    @Test
    fun `a day adds up its expenses but not its income`() {
        val day = LocalDate.of(2027, 1, 5)
        fun transaction(category: Category, amount: Long, date: LocalDate) =
            Transaction(type = category.type, amountHalalas = amount, category = category, date = date, createdAt = 0)

        val groups = listOf(
            transaction(Category.DINING, 4500, day),
            transaction(Category.SALARY, 700_000, day),
            transaction(Category.TRANSPORT, 9000, day),
            transaction(Category.DINING, 100, day.minusDays(1)),
        ).groupByDay()

        assertEquals(listOf(day, day.minusDays(1)), groups.map { it.date })
        assertEquals(listOf(13_500L, 100L), groups.map { it.spentHalalas })
        assertEquals(3, groups.first().transactions.size)
    }
}
