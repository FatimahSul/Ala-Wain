package com.alawain.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.Insight
import com.alawain.app.domain.Money
import com.alawain.app.ui.theme.AppTheme

private enum class Mood { CAREFUL, NEUTRAL, GOOD }

private class InsightText(val mood: Mood, val title: String, val body: String)

/** The mood is in the words too, so nothing depends on the colour alone. */
@Composable
fun InsightCard(insight: Insight, onClick: (() -> Unit)? = null) {
    val colors = AppTheme.colors
    val text = textOf(insight)
    val (background, textColor) = when (text.mood) {
        Mood.CAREFUL -> colors.insight to colors.onInsight
        Mood.NEUTRAL -> colors.soft to colors.ink
        Mood.GOOD -> colors.goodNews to colors.ink
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(text.title, style = MaterialTheme.typography.titleLarge, color = textColor)
        Text(text.body, style = MaterialTheme.typography.bodyMedium, color = textColor)
    }
}

@Composable
private fun textOf(insight: Insight): InsightText = when (insight) {
    is Insight.Overspending -> InsightText(
        Mood.CAREFUL,
        stringResource(R.string.insight_overspending),
        listOfNotNull(
            stringResource(R.string.insight_overspending_body, Money.formatRounded(insight.overHalalas)),
            insight.dailyHalalas?.let {
                stringResource(R.string.insight_overspending_daily, Money.formatRoundedDown(it))
            },
        ).joinToString(" "),
    )
    is Insight.DailyAllowance -> InsightText(
        Mood.NEUTRAL,
        stringResource(R.string.insight_daily),
        stringResource(R.string.insight_daily_body, Money.formatRoundedDown(insight.halalas)),
    )
    is Insight.CategoryChange -> {
        val category = stringResource(insight.category.label)
        if (insight.percent > 0) {
            InsightText(
                Mood.CAREFUL,
                stringResource(R.string.insight_category_up, category),
                stringResource(R.string.insight_category_up_body, insight.percent),
            )
        } else {
            InsightText(
                Mood.GOOD,
                stringResource(R.string.insight_category_down, category),
                stringResource(R.string.insight_category_down_body, -insight.percent),
            )
        }
    }
    is Insight.FirstWeek -> InsightText(
        Mood.NEUTRAL,
        stringResource(R.string.insight_first_week),
        stringResource(R.string.insight_first_week_body, insight.percent),
    )
    is Insight.Saved -> InsightText(
        Mood.GOOD,
        stringResource(R.string.insight_saved),
        stringResource(R.string.insight_saved_body, insight.percent),
    )
    is Insight.SpentMoreThanIncome -> InsightText(
        Mood.CAREFUL,
        stringResource(R.string.insight_over_income),
        stringResource(R.string.insight_over_income_body, Money.formatRounded(insight.overHalalas)),
    )
    is Insight.TopCategory -> InsightText(
        Mood.NEUTRAL,
        // Only expense totals reach here, and those always have a category.
        stringResource(R.string.insight_top, insight.share.category?.let { stringResource(it.label) }.orEmpty()),
        stringResource(R.string.insight_top_body, insight.share.percent),
    )
}
