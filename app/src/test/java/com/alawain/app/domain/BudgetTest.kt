package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class BudgetTest {

    private val january = Cycle.containing(LocalDate.of(2027, 1, 5), 1)
    private val total = BudgetChange.TOTAL

    @Test
    fun `each cycle keeps the budget it had`() {
        val changes = listOf(
            BudgetChange(total, january.previous.start, 300_000),
            BudgetChange(total, january.start, 400_000),
            BudgetChange("DINING", january.previous.start, 50_000),
            BudgetChange("DINING", january.start, null),
            BudgetChange("SPACE_TRAVEL", january.start, 1),
        )
        assertEquals(mapOf(null to 400_000L), changes.limitsFor(january))
        assertEquals(mapOf(null to 300_000L, Category.DINING to 50_000L), changes.limitsFor(january.previous))
        assertEquals(emptyMap<Category?, Long>(), changes.limitsFor(january.previous.previous))
    }

    @Test
    fun `levels change exactly at the limits`() {
        fun level(spent: Long) = BudgetLine(null, 10_000, spent).level
        assertEquals(BudgetLevel.OK, level(7_999))
        assertEquals(BudgetLevel.NEAR, level(8_000))
        assertEquals(BudgetLevel.NEAR, level(9_999))
        assertEquals(BudgetLevel.REACHED, level(10_000))
        assertEquals(BudgetLevel.OVER, level(10_001))
    }

    @Test
    fun `a tiny limit cannot break the percentage`() {
        assertEquals(9_999, BudgetLine(null, 1, 9_999_999_999).percent)
        assertEquals(99, percentOf(9_999, 10_000))
    }

    @Test
    fun `the most serious alert goes first and the total wins a tie`() {
        val nearTotal = BudgetLine(null, 100, 85)
        val overDining = BudgetLine(Category.DINING, 50, 60)
        assertEquals(overDining, BudgetAlert.next(listOf(nearTotal, overDining), emptyMap())?.line)

        val nearDining = BudgetLine(Category.DINING, 100, 85)
        assertNull(BudgetAlert.next(listOf(nearDining, nearTotal), emptyMap())?.line?.category)

        val dining = mapOf<Category?, Set<Int>>(Category.DINING to setOf(80, 100))
        assertEquals(nearTotal, BudgetAlert.next(listOf(nearTotal, overDining), dining)?.line)
        assertNull(BudgetAlert.next(listOf(overDining), dining))
    }
}
