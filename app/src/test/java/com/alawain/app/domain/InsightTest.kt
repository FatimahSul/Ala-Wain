package com.alawain.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class InsightTest {

    /** A cycle of exactly 30 days, on its 10th day. */
    private val cycle = Cycle.containing(LocalDate.of(2026, 11, 10), 1)
    private val today = LocalDate.of(2026, 11, 10)
    private val previous = cycle.previous

    private fun of(category: Category, riyals: Long, date: LocalDate, fixed: Boolean = category.usuallyFixed) =
        Transaction(
            type = category.type,
            amountHalalas = riyals * 100,
            category = category,
            date = date,
            isFixed = fixed,
            createdAt = 0,
        )

    private fun insights(
        vararg all: Transaction,
        limit: Long? = null,
        on: LocalDate = today,
        first: LocalDate? = all.minOfOrNull { it.date },
    ) = insightsFor(all.toList(), cycle, on, first, limit?.times(100))

    private fun day(number: Int) = cycle.start.plusDays(number - 1L)
    private fun dayBefore(number: Int) = previous.start.plusDays(number - 1L)

    @Test
    fun `forecast matches the example in the requirements`() {
        val result = insights(of(Category.HOUSING, 1500, day(1)), of(Category.DINING, 1000, day(5)), limit = 4000)
        // 2,500 + 100 x 20 = 4,500, and 1,500 left over 20 days.
        assertEquals(listOf(Insight.Overspending(500_00, 75_00)), result)
    }

    @Test
    fun `before day 7 there is an allowance but no forecast`() {
        val spent = of(Category.DINING, 1000, day(1))
        assertEquals(listOf(Insight.DailyAllowance(125_00)), insights(spent, limit = 4000, on = day(6)))
        assertTrue(insights(spent, limit = 4000, on = day(7)).single() is Insight.Overspending)
    }

    @Test
    fun `a pace that fits the budget gives an allowance`() {
        assertEquals(
            listOf(Insight.DailyAllowance(195_00)),
            insights(of(Category.DINING, 100, day(5)), limit = 4000),
        )
    }

    @Test
    fun `budget insights stop when there is nothing left to plan`() {
        val spent = of(Category.DINING, 1000, day(5))
        assertTrue("no budget", insights(spent).isEmpty())
        assertTrue("used up", insights(spent, limit = 1000).isEmpty())
        assertTrue("over", insights(spent, limit = 900).isEmpty())
        assertTrue("last day", insights(spent, limit = 4000, on = cycle.end).isEmpty())
        assertEquals("under a riyal a day", null, (insights(spent, limit = 1010).single() as Insight.Overspending).dailyHalalas)
    }

    @Test
    fun `a category change needs both 15 percent and 50 riyals`() {
        fun change(before: Long, now: Long) =
            insights(of(Category.DINING, before, dayBefore(1)), of(Category.DINING, now, day(1)))
        assertEquals(listOf(Insight.CategoryChange(Category.DINING, 20)), change(350, 420))
        assertEquals(listOf(Insight.CategoryChange(Category.DINING, -20)), change(350, 280))
        assertEquals("exactly at both", 1, change(100, 150).size)
        assertTrue("49 riyals", change(100, 149).isEmpty())
        assertTrue("14 percent", change(1000, 1140).isEmpty())
    }

    @Test
    fun `category changes compare the same days and ignore what cannot be compared`() {
        assertTrue(
            "later days of the last cycle don't count",
            insights(
                of(Category.DINING, 100, dayBefore(1)),
                of(Category.DINING, 900, dayBefore(11)),
                of(Category.DINING, 100, day(1)),
            ).isEmpty(),
        )
        assertTrue(
            "new category",
            insights(of(Category.DINING, 100, dayBefore(1)), of(Category.DINING, 100, day(1)), of(Category.LEISURE, 500, day(1)))
                .isEmpty(),
        )
        assertTrue("rent not paid yet", insights(of(Category.HOUSING, 1500, dayBefore(1))).isEmpty())
        assertTrue(
            "recording started on day 4",
            insights(of(Category.DINING, 100, dayBefore(4)), of(Category.DINING, 900, day(1))).isEmpty(),
        )
    }

    @Test
    fun `shows the biggest rise and the biggest drop`() {
        val result = insights(
            of(Category.DINING, 100, dayBefore(1)), of(Category.DINING, 200, day(1)),
            of(Category.SHOPPING, 1000, dayBefore(1)), of(Category.SHOPPING, 1500, day(1)),
            of(Category.LEISURE, 400, dayBefore(1)), of(Category.LEISURE, 100, day(1)),
        )
        val changes = result.filterIsInstance<Insight.CategoryChange>()
        assertEquals(listOf(Category.SHOPPING, Category.LEISURE), changes.map { it.category })
        assertEquals(listOf(50, -75), changes.map { it.percent })
    }

    @Test
    fun `first week counts seven days against this cycle's income`() {
        val salary = of(Category.SALARY, 7000, day(1))
        val spending = arrayOf(of(Category.HOUSING, 1500, day(1)), of(Category.DINING, 670, day(7)), of(Category.DINING, 900, day(8)))
        assertEquals(listOf(Insight.FirstWeek(31)), insights(salary, *spending))
        assertTrue("no income", insights(*spending).isEmpty())
        assertTrue("day 6", insights(salary, spending[0], on = day(6)).isEmpty())
        assertTrue("started on day 4", insights(of(Category.SALARY, 7000, day(4)), of(Category.DINING, 100, day(5))).isEmpty())
    }

    @Test
    fun `last cycle says what stayed or what was missing`() {
        val salary = of(Category.SALARY, 7000, dayBefore(1))
        assertEquals(listOf(Insight.Saved(41)), insights(salary, of(Category.HOUSING, 4130, dayBefore(20))))
        assertEquals(listOf(Insight.SpentMoreThanIncome(500_00)), insights(salary, of(Category.HOUSING, 7500, dayBefore(20))))
        assertTrue("nothing spent", insights(salary).isEmpty())
        assertTrue("nothing stayed", insights(salary, of(Category.HOUSING, 7000, dayBefore(20))).isEmpty())
        val late = of(Category.SALARY, 7000, dayBefore(4))
        assertTrue("started on day 4", insights(late, of(Category.HOUSING, 100, dayBefore(20))).isEmpty())
    }

    @Test
    fun `top category waits for five expenses`() {
        val four = Array(4) { of(Category.DINING, 30, day(1)) }
        assertTrue(insights(*four).isEmpty())
        val result = insights(*four, of(Category.TRANSPORT, 30, day(2)))
        assertEquals(listOf(Insight.TopCategory(CategoryShare(Category.DINING, 120_00, 80))), result)
    }

    @Test
    fun `the budget warning comes first`() {
        val result = insights(
            of(Category.SALARY, 7000, dayBefore(1)), of(Category.DINING, 100, dayBefore(1)),
            of(Category.SALARY, 7000, day(1)), of(Category.DINING, 1000, day(1)),
            limit = 2000,
        )
        assertEquals(
            listOf(Insight.Overspending::class, Insight.CategoryChange::class, Insight.FirstWeek::class, Insight.Saved::class),
            result.map { it::class },
        )
    }

    @Test
    fun `days and average leave fixed expenses out, categories and cycles keep them`() {
        val all = listOf(
            of(Category.DINING, 700, previous.previous.end),
            of(Category.HOUSING, 1500, day(1)),
            of(Category.DINING, 200, day(3)),
            of(Category.DINING, 100, today),
        )
        val result = Analytics.of(all, cycle, today, all.first().date, limitHalalas = null)
        assertEquals(10, result.days.size)
        assertEquals(listOf(0L, 200_00L, 100_00L), listOf(result.days[0], result.days[2], result.days[9]).map { it.halalas })
        assertEquals(DaySpending(day(3), 200_00), result.busiestDay)
        assertEquals(30_00, result.dailyAverageHalalas)
        assertEquals(listOf(Category.HOUSING, Category.DINING), result.categories.map { it.category })
        // A cycle in the middle with nothing in it still shows, as zero.
        assertEquals(listOf(700_00L, 0L, 1800_00L), result.cycles.map { it.halalas })
        assertEquals(cycle, result.cycles.last().cycle)
    }

    @Test
    fun `compares six cycles at most`() {
        val old = of(Category.DINING, 10, today.minusYears(2))
        assertEquals(6, Analytics.of(listOf(old), cycle, today, old.date, null).cycles.size)
    }

    @Test
    fun `a cycle is named after the month most of it is in`() {
        val january = LocalDate.of(2027, 1, 5)
        assertEquals(YearMonth.of(2027, 1), Cycle.containing(january, 27).mainMonth)
        assertEquals(YearMonth.of(2027, 1), Cycle.containing(january, 1).mainMonth)
        assertEquals(YearMonth.of(2026, 12), Cycle.containing(january, 10).mainMonth)
    }
}
