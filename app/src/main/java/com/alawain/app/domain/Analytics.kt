package com.alawain.app.domain

import java.time.LocalDate

data class DaySpending(val date: LocalDate, val halalas: Long)

data class CycleTotal(val cycle: Cycle, val halalas: Long)

/** Everything the analytics screen draws. */
data class Analytics(
    val summary: CycleSummary,
    /** From the first day to today. Fixed expenses are left out, or the rent would flatten every other day. */
    val days: List<DaySpending>,
    val dailyAverageHalalas: Long,
    /** Every category with spending, biggest first. */
    val categories: List<CategoryShare>,
    /** Oldest first, ending with the current one. Starts at the first cycle that has anything recorded. */
    val cycles: List<CycleTotal>,
    val insights: List<Insight>,
) {
    val busiestDay: DaySpending? get() = days.maxByOrNull { it.halalas }?.takeIf { it.halalas > 0 }

    companion object {
        const val CYCLES = 6

        /** The cycles on the comparison chart, newest first. */
        fun cyclesUpTo(cycle: Cycle): List<Cycle> = generateSequence(cycle) { it.previous }.take(CYCLES).toList()

        /** @param transactions everything in [cyclesUpTo]. */
        fun of(
            transactions: List<Transaction>,
            cycle: Cycle,
            today: LocalDate,
            firstRecordedDate: LocalDate,
            limitHalalas: Long?,
        ): Analytics {
            val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
            val current = expenses.filter { it.date in cycle.start..cycle.end }
            val perDay = current.filterNot { it.isFixed }.groupBy { it.date }
            return Analytics(
                summary = CycleSummary.of(transactions, cycle, today, firstRecordedDate),
                days = (0L until cycle.dayNumber(today)).map { day ->
                    val date = cycle.start.plusDays(day)
                    DaySpending(date, perDay[date].orEmpty().sumOf { it.amountHalalas })
                },
                dailyAverageHalalas = dailyAverage(current, cycle, today),
                categories = current.sharesByCategory(),
                cycles = cyclesUpTo(cycle).filter { it.end >= firstRecordedDate }.reversed().map { each ->
                    CycleTotal(each, expenses.filter { it.date in each.start..each.end }.sumOf { it.amountHalalas })
                },
                insights = insightsFor(transactions, cycle, today, firstRecordedDate, limitHalalas),
            )
        }
    }
}

/** Expenses that aren't fixed, divided by the days gone by, today included. */
fun dailyAverage(cycleExpenses: List<Transaction>, cycle: Cycle, today: LocalDate): Long =
    cycleExpenses.filterNot { it.isFixed }.sumOf { it.amountHalalas } / cycle.dayNumber(today)
