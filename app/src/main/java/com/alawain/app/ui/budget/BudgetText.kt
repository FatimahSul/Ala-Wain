package com.alawain.app.ui.budget

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.alawain.app.R
import com.alawain.app.domain.BudgetAlert
import com.alawain.app.domain.BudgetLevel
import com.alawain.app.domain.BudgetLine
import com.alawain.app.domain.Money
import com.alawain.app.ui.common.label

@Composable
fun statusText(line: BudgetLine): String = when (line.level) {
    BudgetLevel.OK -> stringResource(R.string.budget_left, Money.format(line.remainingHalalas))
    BudgetLevel.NEAR -> stringResource(R.string.budget_near, Money.format(line.remainingHalalas))
    BudgetLevel.REACHED -> stringResource(R.string.budget_reached)
    BudgetLevel.OVER -> stringResource(R.string.budget_over, Money.format(-line.remainingHalalas))
}

@Composable
fun alertText(alert: BudgetAlert): String {
    val line = alert.line
    val category = line.category?.let { stringResource(it.label) }
    return when (line.level) {
        BudgetLevel.OVER -> {
            val over = Money.format(-line.remainingHalalas)
            category?.let { stringResource(R.string.alert_over, over, it) }
                ?: stringResource(R.string.alert_over_total, over)
        }
        BudgetLevel.REACHED ->
            category?.let { stringResource(R.string.alert_reached, it) }
                ?: stringResource(R.string.alert_reached_total)
        BudgetLevel.NEAR, BudgetLevel.OK -> {
            val left = Money.format(line.remainingHalalas)
            category?.let { stringResource(R.string.alert_near, left, it) }
                ?: stringResource(R.string.alert_near_total, left)
        }
    }
}
