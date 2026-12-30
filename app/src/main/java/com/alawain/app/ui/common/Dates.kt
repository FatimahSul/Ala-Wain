package com.alawain.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.alawain.app.R
import com.alawain.app.domain.Cycle
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Such as "27 December to 26 January". */
@Composable
fun cycleLabel(cycle: Cycle): String {
    val format = DateTimeFormatter.ofPattern("d MMMM", LocalConfiguration.current.locales[0])
    return stringResource(R.string.cycle_range, format.format(cycle.start), format.format(cycle.end))
}

/** Compares with the same days of the previous cycle. */
@Composable
fun changeText(percent: Int): String = when {
    percent < 0 -> stringResource(R.string.home_change_less, -percent)
    percent > 0 -> stringResource(R.string.home_change_more, percent)
    else -> stringResource(R.string.home_change_same)
}

/** "Today", "Yesterday", or a date such as "Friday 1 January", with the year when it isn't this one. */
@Composable
fun dayLabel(
    date: LocalDate,
    today: LocalDate = LocalDate.now(),
    withWeekday: Boolean = true,
    withYear: Boolean = date.year != today.year,
): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    else -> {
        val weekday = if (withWeekday) "EEEE " else ""
        val year = if (withYear) " yyyy" else ""
        DateTimeFormatter
            .ofPattern("${weekday}d MMMM$year", LocalConfiguration.current.locales[0])
            .format(date)
    }
}
