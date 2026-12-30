package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class CycleTest {

    private fun day(text: String) = LocalDate.parse(text)

    @Test
    fun `a payday cycle crosses the new year`() {
        val cycle = Cycle(day("2026-12-27"), day("2027-01-26"))
        assertEquals(cycle, Cycle.containing(day("2027-01-05"), 27))
        assertEquals(cycle, Cycle.containing(day("2026-12-27"), 27))
        assertEquals(cycle, Cycle.containing(day("2027-01-26"), 27))
        assertEquals(day("2027-01-27"), Cycle.containing(day("2027-01-27"), 27).start)
        assertEquals(31, cycle.lengthInDays)
        assertEquals(10, cycle.dayNumber(day("2027-01-05")))
    }

    @Test
    fun `day 1 is the calendar month`() {
        assertEquals(Cycle(day("2027-02-01"), day("2027-02-28")), Cycle.containing(day("2027-02-28"), 1))
    }

    @Test
    fun `every date for three years belongs to one unbroken cycle, whatever the start day`() {
        for (startDay in Cycle.START_DAYS) {
            var date = day("2026-01-01")
            while (date < day("2029-01-01")) {
                val cycle = Cycle.containing(date, startDay)
                assert(date in cycle.start..cycle.end)
                assertEquals(startDay, cycle.start.dayOfMonth)
                assertEquals(cycle, Cycle.containing(cycle.end, startDay))
                assertEquals(Cycle.containing(cycle.start.minusDays(1), startDay), cycle.previous)
                assert(cycle.lengthInDays in 28..31)
                date = date.plusDays(1)
            }
        }
    }

    @Test
    fun `days some months lack are refused`() {
        assertThrows(IllegalArgumentException::class.java) { Cycle.containing(day("2027-01-05"), 29) }
        assertThrows(IllegalArgumentException::class.java) { Cycle.containing(day("2027-01-05"), 0) }
    }
}
