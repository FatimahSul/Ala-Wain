package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SampleDataTest {

    private val notes = SampleNote.entries.associateWith { it.name }

    private fun analytics(today: LocalDate, startDay: Int): Analytics {
        val cycle = Cycle.containing(today, startDay)
        val all = SampleData.transactions(cycle, today, notes)
        return Analytics.of(all, cycle, today, all.minOf { it.date }, SampleData.BUDGET_HALALAS)
    }

    @Test
    fun `works on every day of the year with any start day`() {
        val first = LocalDate.of(2027, 1, 1)
        (0L until 365L).forEach { offset ->
            val today = first.plusDays(offset)
            listOf(1, 15, 28).forEach { startDay ->
                val cycle = Cycle.containing(today, startDay)
                val all = SampleData.transactions(cycle, today, notes)
                assertTrue(all.all { it.date <= today && it.amountHalalas > 0 && it.type == it.category.type })
                assertEquals(6, analytics(today, startDay).cycles.size)
                // Every sample cycle ends below its income and starts on its first day.
                assertEquals(SampleData.firstDay(cycle), all.minOf { it.date })
            }
        }
    }

    @Test
    fun `shows every kind of insight worth demonstrating by the middle of a cycle`() {
        listOf(10, 14, 18, 22).forEach { day ->
            val result = analytics(LocalDate.of(2027, 1, day), startDay = 1)
            val kinds = result.insights.map { it::class }
            assertEquals("day $day", Insight.Overspending::class, kinds.first())
            assertTrue("day $day", kinds.contains(Insight.FirstWeek::class) && kinds.contains(Insight.Saved::class))
            assertTrue("day $day", result.insights.any { it is Insight.CategoryChange && it.category == Category.DINING })
        }
    }

    @Test
    fun `every note is used`() {
        val today = LocalDate.of(2027, 1, 31)
        val used = SampleData.transactions(Cycle.containing(today, 1), today, notes).map { it.note }.toSet()
        assertEquals(SampleNote.entries.map { it.name }.toSet(), used - "")
    }
}
