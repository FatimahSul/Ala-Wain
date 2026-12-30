package com.alawain.app.domain

import java.time.LocalDate
import kotlin.math.roundToInt

/** How much went to one category. A null category is everything too small for its own block. */
data class CategoryShare(val category: Category?, val halalas: Long, val percent: Int) {
    companion object {
        /** 100% is only said when there is nothing else. */
        fun of(category: Category?, halalas: Long, total: Long): CategoryShare {
            val percent = (halalas * 100.0 / total).roundToInt()
            return CategoryShare(category, halalas, if (halalas < total) percent.coerceAtMost(99) else percent)
        }
    }
}

/** What each category took, biggest first. Expects expenses only. */
fun List<Transaction>.sharesByCategory(): List<CategoryShare> {
    val total = sumOf { it.amountHalalas }
    return groupBy { it.category }
        .map { (category, items) -> CategoryShare.of(category, items.sumOf { it.amountHalalas }, total) }
        .sortedByDescending { it.halalas }
}

/** Someone who started recording later than this in a cycle has no full picture of it. */
private const val LATEST_FIRST_DAY = 3

/** @param firstRecordedDate the oldest transaction in the whole app. */
fun Cycle.isFullyRecorded(firstRecordedDate: LocalDate?): Boolean =
    firstRecordedDate != null && dayNumber(firstRecordedDate) <= LATEST_FIRST_DAY

/** The days of the previous cycle that match the days gone by in this one. */
fun Cycle.sameDaysBefore(today: LocalDate): ClosedRange<LocalDate> =
    previous.start..minOf(previous.start.plusDays(dayNumber(today) - 1L), previous.end)

/** What the home screen says about the current cycle. */
data class CycleSummary(
    val cycle: Cycle,
    val dayNumber: Int,
    val spentHalalas: Long,
    val incomeHalalas: Long,
    /** Biggest first, at most [MAX_SHARES]. */
    val shares: List<CategoryShare>,
    /** 20 means 20% more than the same days of the previous cycle. Null when that can't be compared fairly. */
    val changePercent: Int?,
) {
    companion object {
        const val MAX_SHARES = 5

        /**
         * @param transactions everything from the previous and the current cycle.
         * @param firstRecordedDate the oldest transaction in the whole app.
         */
        fun of(
            transactions: List<Transaction>,
            cycle: Cycle,
            today: LocalDate,
            firstRecordedDate: LocalDate?,
        ): CycleSummary {
            val current = transactions.filter { it.date in cycle.start..cycle.end }
            val expenses = current.filter { it.type == TransactionType.EXPENSE }
            val spent = expenses.sumOf { it.amountHalalas }
            val day = cycle.dayNumber(today)
            return CycleSummary(
                cycle = cycle,
                dayNumber = day,
                spentHalalas = spent,
                incomeHalalas = current.filter { it.type == TransactionType.INCOME }.sumOf { it.amountHalalas },
                shares = expenses.sharesByCategory().joinSmallest(spent),
                changePercent = changePercent(transactions, spent, cycle, today, firstRecordedDate),
            )
        }

        private fun List<CategoryShare>.joinSmallest(total: Long): List<CategoryShare> {
            if (size <= MAX_SHARES) return this
            val rest = drop(MAX_SHARES - 1).sumOf { it.halalas }
            return take(MAX_SHARES - 1) + CategoryShare.of(null, rest, total)
        }

        /** Compares the first 10 days with the first 10 days, never with a whole month. */
        private fun changePercent(
            transactions: List<Transaction>,
            spent: Long,
            cycle: Cycle,
            today: LocalDate,
            firstRecordedDate: LocalDate?,
        ): Int? {
            if (!cycle.previous.isFullyRecorded(firstRecordedDate)) return null
            val before = transactions
                .filter { it.type == TransactionType.EXPENSE && it.date in cycle.sameDaysBefore(today) }
                .sumOf { it.amountHalalas }
            return if (before == 0L) null else ((spent - before) * 100.0 / before).roundToInt()
        }
    }
}
