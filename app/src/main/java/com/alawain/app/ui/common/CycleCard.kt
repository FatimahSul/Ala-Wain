package com.alawain.app.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawain.app.R
import com.alawain.app.domain.CycleSummary
import com.alawain.app.domain.Money
import com.alawain.app.domain.percentOf
import com.alawain.app.ui.theme.AppTheme
import kotlin.math.absoluteValue

private class Fact(@param:StringRes val label: Int, val halalas: Long)

/**
 * The dark card at the top. With a budget it leads with what is left of it.
 * Without one it leads with what was spent, next to the income.
 */
@Composable
fun CycleCard(summary: CycleSummary, limitHalalas: Long?) {
    val spent = summary.spentHalalas
    val income = summary.incomeHalalas
    if (limitHalalas != null) {
        val left = limitHalalas - spent
        CardLayout(
            summary = summary,
            lead = Fact(if (left >= 0) R.string.card_left else R.string.card_over, left.absoluteValue),
            facts = buildList {
                add(Fact(R.string.card_budget, limitHalalas))
                if (income > 0) add(Fact(R.string.home_income, income))
            },
            outOf = limitHalalas,
            usedText = R.string.card_budget_used,
        )
    } else {
        val left = income - spent
        CardLayout(
            summary = summary,
            lead = Fact(R.string.home_spent, spent),
            facts = if (income == 0L) {
                emptyList()
            } else {
                listOf(
                    Fact(R.string.home_income, income),
                    Fact(if (left >= 0) R.string.home_income_left else R.string.home_income_over, left.absoluteValue),
                )
            },
            outOf = income.takeIf { it > 0 },
            usedText = R.string.home_income_used,
        )
    }
}

@Composable
private fun CardLayout(
    summary: CycleSummary,
    lead: Fact,
    facts: List<Fact>,
    outOf: Long?,
    @StringRes usedText: Int,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(colors.hero)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {},
            ) {
                Text(
                    stringResource(lead.label),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onHeroMuted,
                )
                Text(
                    text = Money.format(lead.halalas),
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onHero,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = 46.sp, stepSize = 1.sp),
                )
                Text(
                    stringResource(R.string.currency),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onHero,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                facts.forEach { SideFact(it) }
            }
        }
        if (outOf != null) {
            MoneyAndTimeBar(
                used = (summary.spentHalalas.toFloat() / outOf).coerceAtMost(1f),
                time = summary.dayNumber.toFloat() / summary.cycle.lengthInDays,
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (outOf != null) {
                Text(
                    stringResource(usedText, percentOf(summary.spentHalalas, outOf)),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onHeroMuted,
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                stringResource(
                    if (outOf != null) R.string.home_day_with_line else R.string.home_day,
                    summary.dayNumber,
                    summary.cycle.lengthInDays,
                ),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onHeroMuted,
            )
        }
    }
}

@Composable
private fun SideFact(fact: Fact) {
    val colors = AppTheme.colors
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(stringResource(fact.label), style = MaterialTheme.typography.labelSmall, color = colors.onHeroMuted)
        Text(Money.format(fact.halalas), style = MaterialTheme.typography.titleMedium, color = colors.onHero)
    }
}

/** The fill is money, the line is time. A fill past the line means spending faster than the days go by. */
@Composable
private fun MoneyAndTimeBar(used: Float, time: Float) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .fillMaxWidth()
            .height(20.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(colors.heroTrack),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(used)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(colors.dining),
            )
        }
        Box(
            Modifier
                .align(BiasAlignment(horizontalBias = time * 2 - 1, verticalBias = 0f))
                .width(3.dp)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(colors.onHero),
        )
    }
}
