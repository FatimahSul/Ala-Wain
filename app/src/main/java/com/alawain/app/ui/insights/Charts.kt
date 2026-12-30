package com.alawain.app.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawain.app.R
import com.alawain.app.domain.CategoryShare
import com.alawain.app.domain.CycleTotal
import com.alawain.app.domain.DaySpending
import com.alawain.app.domain.Money
import com.alawain.app.ui.common.colorOf
import com.alawain.app.ui.common.dayLabel
import com.alawain.app.ui.common.label
import com.alawain.app.ui.theme.AppTheme
import java.time.format.DateTimeFormatter

/** Early in a cycle the empty days keep their place, so two days don't become two giant bars. */
private const val MIN_SLOTS = 7

/** One bar per day, today last. Screen readers get the average and the busiest day from the texts around it. */
@Composable
fun DailyChart(days: List<DaySpending>) {
    val colors = AppTheme.colors
    val highest = days.maxOf { it.halalas }.coerceAtLeast(1)
    val emptySlots = (MIN_SLOTS - days.size).coerceAtLeast(0)
    Column(Modifier.clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(92.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(if (days.size > 14) 3.dp else 7.dp),
            ) {
                days.forEachIndexed { index, day ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(day.halalas.toFloat() / highest)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(if (index == days.lastIndex) colors.button else colors.shopping),
                    )
                }
                repeat(emptySlots) { Spacer(Modifier.weight(1f)) }
            }
            HorizontalDivider(color = colors.line)
        }
        Row(Modifier.fillMaxWidth()) {
            if (days.size > 1) {
                val today = days.last().date
                Text(
                    dayLabel(days.first().date, today, withWeekday = false, withYear = false),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                    modifier = Modifier.weight(1f),
                )
            }
            if (emptySlots == 0) {
                Text(
                    stringResource(R.string.today),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted,
                )
            }
        }
    }
}

@Composable
fun CategoryBars(shares: List<CategoryShare>) {
    // Enlarged text needs the whole width, so the bar moves below it.
    val stacked = LocalDensity.current.fontScale > 1.3f
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        shares.forEach { share ->
            if (stacked) {
                Column(
                    Modifier.semantics(mergeDescendants = true) {},
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CategoryName(share, Modifier.weight(1f))
                        CategoryAmount(share)
                    }
                    ShareBar(share, Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    Modifier.semantics(mergeDescendants = true) {},
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CategoryName(share, Modifier.width(84.dp))
                    ShareBar(share, Modifier.weight(1f))
                    CategoryAmount(share, Modifier.widthIn(min = 88.dp))
                }
            }
        }
    }
}

@Composable
private fun CategoryName(share: CategoryShare, modifier: Modifier) {
    val category = share.category ?: return
    Text(
        stringResource(category.label),
        style = MaterialTheme.typography.bodyMedium,
        color = AppTheme.colors.ink,
        modifier = modifier,
    )
}

@Composable
private fun CategoryAmount(share: CategoryShare, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(Money.format(share.halalas), style = MaterialTheme.typography.titleMedium, color = colors.ink)
        Text(
            if (share.percent == 0) stringResource(R.string.percent_tiny) else stringResource(R.string.percent, share.percent),
            style = MaterialTheme.typography.labelSmall,
            color = colors.muted,
        )
    }
}

@Composable
private fun ShareBar(share: CategoryShare, modifier: Modifier) {
    val colors = AppTheme.colors
    val category = share.category ?: return
    Box(
        modifier
            .height(14.dp)
            .clip(CircleShape)
            .background(colors.soft),
    ) {
        Box(
            Modifier
                .fillMaxWidth((share.percent / 100f).coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(CircleShape)
                .background(colors.colorOf(category)),
        )
    }
}

@Composable
fun CycleChart(cycles: List<CycleTotal>) {
    val colors = AppTheme.colors
    val highest = cycles.maxOf { it.halalas }.coerceAtLeast(1)
    val month = DateTimeFormatter.ofPattern("MMM", LocalConfiguration.current.locales[0])
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        cycles.forEachIndexed { index, total ->
            val isCurrent = index == cycles.lastIndex
            Column(
                Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {},
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ShrinkingText(
                    Money.formatRounded(total.halalas),
                    MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    colors.ink,
                )
                Box(
                    Modifier
                        .widthIn(max = 72.dp)
                        .fillMaxWidth()
                        .height((84 * (total.halalas.toFloat() / highest)).coerceAtLeast(3f).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCurrent) colors.button else colors.transport),
                )
                ShrinkingText(
                    if (isCurrent) stringResource(R.string.insights_current) else month.format(total.cycle.mainMonth),
                    MaterialTheme.typography.labelSmall,
                    colors.muted,
                )
            }
        }
    }
}

/** Six columns are narrow, so a long number gets smaller instead of breaking. */
@Composable
private fun ShrinkingText(text: String, style: TextStyle, color: Color) {
    // The height stays the same at every size, so all the bars stand on one line.
    Box(Modifier.height(with(LocalDensity.current) { style.lineHeight.toDp() }), contentAlignment = Alignment.Center) {
        Text(
            text,
            style = style.copy(lineHeight = TextUnit.Unspecified),
            color = color,
            maxLines = 1,
            textAlign = TextAlign.Center,
            autoSize = TextAutoSize.StepBased(minFontSize = (7 / LocalDensity.current.fontScale).sp, maxFontSize = style.fontSize, stepSize = 0.5.sp),
        )
    }
}
