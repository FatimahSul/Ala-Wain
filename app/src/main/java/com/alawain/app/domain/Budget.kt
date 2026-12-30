package com.alawain.app.domain

import androidx.room.Entity
import java.time.LocalDate

/**
 * A limit the user set, from a date onwards. Changes are added, not overwritten,
 * so an old cycle keeps the budget it really had.
 */
@Entity(tableName = "budgets", primaryKeys = ["scope", "effectiveFrom"])
data class BudgetChange(
    /** A category's name, or [TOTAL] for the whole cycle. */
    val scope: String,
    val effectiveFrom: LocalDate,
    /** Null means the limit was removed. */
    val amountHalalas: Long?,
) {
    companion object {
        const val TOTAL = "TOTAL"
        fun scopeOf(category: Category?): String = category?.name ?: TOTAL
    }
}

/** The limits in force during a cycle. The null key is the total budget. */
fun List<BudgetChange>.limitsFor(cycle: Cycle): Map<Category?, Long> =
    filter { it.effectiveFrom <= cycle.end }
        .groupBy { it.scope }
        .mapNotNull { (scope, changes) ->
            val amount = changes.maxBy { it.effectiveFrom }.amountHalalas ?: return@mapNotNull null
            if (scope == BudgetChange.TOTAL) return@mapNotNull null to amount
            // A category from a newer version of the app is skipped.
            Category.entries.firstOrNull { it.name == scope }?.let { it to amount }
        }
        .toMap()

/** Rounded down, so 99.9% never claims to be 100%. Capped, so a tiny limit can't give a number too long to show. */
fun percentOf(part: Long, whole: Long): Int = (part * 100 / whole).coerceAtMost(9_999).toInt()

enum class BudgetLevel { OK, NEAR, REACHED, OVER }

/** One limit and what was spent against it. A null category is the total budget. */
data class BudgetLine(val category: Category?, val limitHalalas: Long, val spentHalalas: Long) {
    val remainingHalalas: Long get() = limitHalalas - spentHalalas
    val percent: Int get() = percentOf(spentHalalas, limitHalalas)
    val level: BudgetLevel
        get() = when {
            spentHalalas > limitHalalas -> BudgetLevel.OVER
            spentHalalas == limitHalalas -> BudgetLevel.REACHED
            percent >= BudgetAlert.NEAR -> BudgetLevel.NEAR
            else -> BudgetLevel.OK
        }
}

/** Something worth telling the user right after they record an expense. */
data class BudgetAlert(val line: BudgetLine, val threshold: Int) {
    companion object {
        const val NEAR = 80
        const val FULL = 100
        val THRESHOLDS = listOf(NEAR, FULL)

        /**
         * Picks at most one alert: the most serious, and the total before a category.
         * Another one that is also due keeps waiting for the next expense instead of getting lost.
         *
         * @param sent the thresholds already announced in this cycle, for each line's category.
         */
        fun next(lines: List<BudgetLine>, sent: Map<Category?, Set<Int>>): BudgetAlert? =
            lines.mapNotNull { line ->
                val reached = THRESHOLDS.lastOrNull { line.percent >= it } ?: return@mapNotNull null
                BudgetAlert(line, reached).takeIf { reached > (sent[line.category]?.maxOrNull() ?: 0) }
            }.sortedWith(compareByDescending<BudgetAlert> { it.threshold }.thenBy { it.line.category != null })
                .firstOrNull()
    }
}
