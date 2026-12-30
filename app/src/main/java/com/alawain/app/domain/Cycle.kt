package com.alawain.app.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** The user's own month. With a start day of 27 it runs from 27 December to 26 January. */
data class Cycle(val start: LocalDate, val end: LocalDate) {

    val lengthInDays: Int get() = ChronoUnit.DAYS.between(start, end).toInt() + 1

    val previous: Cycle get() = Cycle(start.minusMonths(1), start.minusDays(1))

    /** The month most of its days are in, which is what people call it: 27 December to 26 January is January. */
    val mainMonth: YearMonth get() = YearMonth.from(if (start.dayOfMonth <= 15) start else end)

    /** 1 on the first day. */
    fun dayNumber(date: LocalDate): Int = ChronoUnit.DAYS.between(start, date).toInt() + 1

    companion object {
        /** Stops at 28 because not every month has a 29th, 30th or 31st. */
        val START_DAYS = 1..28

        fun containing(date: LocalDate, startDay: Int): Cycle {
            require(startDay in START_DAYS) { "A cycle can't start on day $startDay" }
            val thisMonth = date.withDayOfMonth(startDay)
            val start = if (date < thisMonth) thisMonth.minusMonths(1) else thisMonth
            return Cycle(start, start.plusMonths(1).minusDays(1))
        }
    }
}
