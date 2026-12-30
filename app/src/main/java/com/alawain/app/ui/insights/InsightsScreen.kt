package com.alawain.app.ui.insights

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.Analytics
import com.alawain.app.domain.Insight
import com.alawain.app.domain.Money
import com.alawain.app.ui.common.InsightCard
import com.alawain.app.ui.common.NothingYet
import com.alawain.app.ui.common.ScreenHeader
import com.alawain.app.ui.common.SectionTitle
import com.alawain.app.ui.common.changeText
import com.alawain.app.ui.common.cycleLabel
import com.alawain.app.ui.common.dayLabel
import com.alawain.app.ui.theme.AppTheme

@Composable
fun InsightsScreen(state: InsightsUiState, onAdd: () -> Unit, onTrySample: () -> Unit) {
    val cycle = when (state) {
        InsightsUiState.Loading -> null
        is InsightsUiState.Empty -> state.cycle
        is InsightsUiState.Ready -> state.analytics.summary.cycle
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(stringResource(R.string.nav_insights), cycle?.let { cycleLabel(it) })
        when (state) {
            InsightsUiState.Loading -> Unit
            is InsightsUiState.Empty -> NothingYet(R.string.insights_empty_body, onAdd, onTrySample)
            is InsightsUiState.Ready -> {
                EveryDay(state.analytics)
                WhereItWent(state.analytics)
                Cycles(state.analytics)
                Noticed(state.analytics.insights)
            }
        }
    }
}

@Composable
private fun EveryDay(analytics: Analytics) = Section(R.string.insights_daily) {
    val busiest = analytics.busiestDay
    if (busiest == null) {
        Caption(stringResource(R.string.insights_daily_none))
        return@Section
    }
    Caption(stringResource(R.string.insights_average, Money.formatRounded(analytics.dailyAverageHalalas)))
    DailyChart(analytics.days)
    Caption(
        stringResource(
            R.string.insights_busiest,
            dayLabel(busiest.date, today = analytics.days.last().date, withWeekday = false, withYear = false),
            Money.format(busiest.halalas),
        ),
    )
}

@Composable
private fun WhereItWent(analytics: Analytics) = Section(R.string.home_where) {
    if (analytics.categories.isEmpty()) {
        Caption(stringResource(R.string.home_nothing_spent))
    } else {
        Caption(stringResource(R.string.insights_total, Money.format(analytics.summary.spentHalalas)))
        CategoryBars(analytics.categories)
    }
}

@Composable
private fun Cycles(analytics: Analytics) = Section(R.string.insights_cycles) {
    if (analytics.cycles.size < 2) {
        Caption(stringResource(R.string.insights_cycles_none))
    } else {
        CycleChart(analytics.cycles)
        analytics.summary.changePercent?.let { Caption(changeText(it)) }
    }
}

@Composable
private fun Noticed(insights: List<Insight>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(R.string.insights_noticed)
        if (insights.isEmpty()) Caption(stringResource(R.string.insights_noticed_none))
        insights.forEach { InsightCard(it) }
        if (insights.any { it is Insight.Overspending }) Caption(stringResource(R.string.insights_forecast_note))
    }
}

@Composable
private fun Section(@StringRes title: Int, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(AppTheme.colors.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SectionTitle(title)
        content()
    }
}

@Composable
private fun Caption(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.muted)
}
