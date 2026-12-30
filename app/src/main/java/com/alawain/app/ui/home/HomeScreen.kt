package com.alawain.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.CycleSummary
import com.alawain.app.domain.Money
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import com.alawain.app.ui.common.CycleCard
import com.alawain.app.ui.common.InsightCard
import com.alawain.app.ui.common.NothingYet
import com.alawain.app.ui.common.ScreenHeader
import com.alawain.app.ui.common.SectionTitle
import com.alawain.app.ui.common.changeText
import com.alawain.app.ui.common.cycleLabel
import com.alawain.app.ui.common.dayLabel
import com.alawain.app.ui.common.label
import com.alawain.app.ui.theme.AppTheme

@Composable
fun HomeScreen(
    state: HomeUiState,
    onOpenSettings: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpen: (Transaction) -> Unit,
    onAdd: () -> Unit,
    onTrySample: () -> Unit,
) {
    val cycle = when (state) {
        HomeUiState.Loading -> null
        is HomeUiState.Empty -> state.cycle
        is HomeUiState.Ready -> state.summary.cycle
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(stringResource(R.string.app_name), cycle?.let { cycleLabel(it) }) {
            SettingsButton(onOpenSettings)
        }
        when (state) {
            HomeUiState.Loading -> Unit
            is HomeUiState.Empty -> NothingYet(R.string.home_empty_body, onAdd, onTrySample)
            is HomeUiState.Ready -> {
                CycleCard(state.summary, state.limitHalalas)
                WhereItWent(state.summary)
                state.insight?.let { InsightCard(it, onClick = onOpenInsights) }
                Latest(state.latest, onOpen, onOpenActivity)
            }
        }
    }
}

@Composable
private fun WhereItWent(summary: CycleSummary) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(R.string.home_where)
        if (summary.shares.isEmpty()) {
            Text(
                stringResource(R.string.home_nothing_spent),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.muted,
            )
        } else {
            SpendingBlocks(summary.shares)
        }
        summary.changePercent?.let { change ->
            Text(
                text = changeText(change),
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted,
            )
        }
    }
}

@Composable
private fun Latest(latest: List<Transaction>, onOpen: (Transaction) -> Unit, onSeeAll: () -> Unit) {
    val colors = AppTheme.colors
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { SectionTitle(R.string.home_latest) }
            TextButton(onClick = onSeeAll) { Text(stringResource(R.string.home_see_all), color = colors.link) }
        }
        latest.forEachIndexed { index, transaction ->
            if (index > 0) HorizontalDivider(color = colors.line)
            LatestRow(transaction) { onOpen(transaction) }
        }
    }
}

/** Reads as a sentence: "90 went to fuel". */
@Composable
private fun LatestRow(transaction: Transaction, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val what = transaction.note.ifEmpty { stringResource(transaction.category.label) }
    val sentence = when (transaction.type) {
        TransactionType.EXPENSE -> stringResource(R.string.home_went_to, what)
        TransactionType.INCOME -> stringResource(R.string.home_came_from, what)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                    append(Money.format(transaction.amountHalalas))
                }
                append(" ")
                append(sentence)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = colors.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            dayLabel(transaction.date, withWeekday = false),
            style = MaterialTheme.typography.labelMedium,
            color = colors.muted,
        )
    }
}

@Composable
private fun SettingsButton(onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(colors.soft)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_settings),
            contentDescription = stringResource(R.string.settings_title),
            tint = colors.ink,
            modifier = Modifier.size(20.dp),
        )
    }
}
