package com.alawain.app.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

/** Something true and worth knowing. Each one comes from a fixed rule, never a guess. */
sealed interface Insight {

    /** At this pace the budget runs out early. [dailyHalalas] is what would still fit, when that is a riyal or more. */
    data class Overspending(val overHalalas: Long, val dailyHalalas: Long?) : Insight

    data class DailyAllowance(val halalas: Long) : Insight

    /** 20 means 20% more than the same days of the previous cycle. */
    data class CategoryChange(val category: Category, val percent: Int) : Insight

    /** How much of the cycle's income went in its first 7 days. */
    data class FirstWeek(val percent: Int) : Insight

    /** What stayed from the previous cycle's income. */
    data class Saved(val percent: Int) : Insight

    data class SpentMoreThanIncome(val overHalalas: Long) : Insight

    data class TopCategory(val share: CategoryShare) : Insight
}

private const val MIN_DAYS = 7
private const val MIN_EXPENSES = 5
private const val MIN_CHANGE_PERCENT = 15
private const val MIN_CHANGE_HALALAS = 50_00L
private const val ONE_RIYAL = 100L

/**
 * The insights there is enough data for, the most useful first.
 *
 * @param transactions everything from the previous and the current cycle, at least.
 * @param firstRecordedDate the oldest transaction in the whole app.
 */
fun insightsFor(
    transactions: List<Transaction>,
    cycle: Cycle,
    today: LocalDate,
    firstRecordedDate: LocalDate?,
    limitHalalas: Long?,
): List<Insight> {
    val expenses = transactions.filter { it.type == TransactionType.EXPENSE }
    val current = expenses.filter { it.date in cycle.start..cycle.end }
    val changes = if (cycle.previous.isFullyRecorded(firstRecordedDate)) {
        categoryChanges(expenses, cycle, today)
    } else {
        emptyList()
    }
    return listOfNotNull(
        limitHalalas?.let { budgetInsight(current, cycle, today, it) },
        changes.firstOrNull { it.percent > 0 },
        if (cycle.isFullyRecorded(firstRecordedDate)) firstWeek(transactions, current, cycle, today) else null,
        if (cycle.previous.isFullyRecorded(firstRecordedDate)) lastCycle(transactions, cycle.previous) else null,
        changes.firstOrNull { it.percent < 0 },
        if (current.size >= MIN_EXPENSES) Insight.TopCategory(current.sharesByCategory().first()) else null,
    )
}

/** Either a warning or what can be spent each day, never both. Past the budget, the card at the top says it. */
private fun budgetInsight(current: List<Transaction>, cycle: Cycle, today: LocalDate, limit: Long): Insight? {
    val spent = current.sumOf { it.amountHalalas }
    val daysLeft = ChronoUnit.DAYS.between(today, cycle.end)
    if (spent >= limit || daysLeft == 0L) return null

    val daily = ((limit - spent) / daysLeft).takeIf { it >= ONE_RIYAL }
    val over = spent + dailyAverage(current, cycle, today) * daysLeft - limit
    return if (cycle.dayNumber(today) >= MIN_DAYS && over >= ONE_RIYAL) {
        Insight.Overspending(over, daily)
    } else {
        daily?.let(Insight::DailyAllowance)
    }
}

/** Biggest difference in money first. Fixed expenses are left out: rent paid two days later isn't a saving. */
private fun categoryChanges(expenses: List<Transaction>, cycle: Cycle, today: LocalDate): List<Insight.CategoryChange> {
    val variable = expenses.filterNot { it.isFixed }
    fun totals(days: ClosedRange<LocalDate>) = variable
        .filter { it.date in days }
        .groupBy { it.category }
        .mapValues { (_, items) -> items.sumOf { it.amountHalalas } }

    val now = totals(cycle.start..today)
    return totals(cycle.sameDaysBefore(today))
        .map { (category, before) ->
            val difference = (now[category] ?: 0) - before
            difference to Insight.CategoryChange(category, (difference * 100.0 / before).roundToInt())
        }
        .filter { (difference, change) ->
            difference.absoluteValue >= MIN_CHANGE_HALALAS && change.percent.absoluteValue >= MIN_CHANGE_PERCENT
        }
        .sortedByDescending { (difference, _) -> difference.absoluteValue }
        .map { (_, change) -> change }
}

private fun firstWeek(
    transactions: List<Transaction>,
    current: List<Transaction>,
    cycle: Cycle,
    today: LocalDate,
): Insight? {
    val income = transactions.incomeIn(cycle)
    val spent = current.filter { cycle.dayNumber(it.date) <= MIN_DAYS }.sumOf { it.amountHalalas }
    if (cycle.dayNumber(today) < MIN_DAYS || income == 0L || spent == 0L) return null
    return Insight.FirstWeek(percentOf(spent, income))
}

private fun lastCycle(transactions: List<Transaction>, last: Cycle): Insight? {
    val income = transactions.incomeIn(last)
    if (income == 0L) return null
    val spent = transactions
        .filter { it.type == TransactionType.EXPENSE && it.date in last.start..last.end }
        .sumOf { it.amountHalalas }
    val percent = percentOf((income - spent).coerceAtLeast(0), income)
    return when {
        spent > income -> Insight.SpentMoreThanIncome(spent - income)
        // Income with no spending at all is a cycle that wasn't recorded, not a saving of 100%.
        spent == 0L || percent == 0 -> null
        else -> Insight.Saved(percent)
    }
}

private fun List<Transaction>.incomeIn(cycle: Cycle): Long =
    filter { it.type == TransactionType.INCOME && it.date in cycle.start..cycle.end }.sumOf { it.amountHalalas }
