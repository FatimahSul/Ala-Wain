package com.alawain.app.domain

import java.time.LocalDate

enum class Period {
    ALL,
    THIS_CYCLE,
    LAST_CYCLE,
    ;

    /** Null means no limit. */
    fun cycle(today: LocalDate, startDay: Int): Cycle? = when (this) {
        ALL -> null
        THIS_CYCLE -> Cycle.containing(today, startDay)
        LAST_CYCLE -> Cycle.containing(today, startDay).previous
    }
}

data class TransactionFilter(
    val search: String = "",
    val type: TransactionType? = null,
    val category: Category? = null,
    val period: Period = Period.ALL,
) {
    val isActive: Boolean get() = this != TransactionFilter()

    /** A category of the other type would match nothing, so it is dropped. */
    fun withType(newType: TransactionType?): TransactionFilter =
        copy(type = newType, category = category?.takeIf { newType == null || it.type == newType })
}

/** One day in the list. */
data class DayGroup(
    val date: LocalDate,
    val spentHalalas: Long,
    val transactions: List<Transaction>,
)

/** Expects the newest first, which is how the database returns them. */
fun List<Transaction>.groupByDay(): List<DayGroup> =
    groupBy { it.date }.map { (date, transactions) ->
        DayGroup(
            date = date,
            spentHalalas = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountHalalas },
            transactions = transactions,
        )
    }
