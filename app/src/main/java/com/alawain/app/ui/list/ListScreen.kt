package com.alawain.app.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.Category
import com.alawain.app.domain.DayGroup
import com.alawain.app.domain.Money
import com.alawain.app.domain.Period
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionFilter
import com.alawain.app.domain.TransactionType
import com.alawain.app.ui.common.CategoryDot
import com.alawain.app.ui.common.PrimaryButton
import com.alawain.app.ui.common.ReportText
import com.alawain.app.ui.common.ScreenHeader
import com.alawain.app.ui.common.colorOf
import com.alawain.app.ui.common.dayLabel
import com.alawain.app.ui.common.label
import com.alawain.app.ui.theme.AppTheme

@Composable
fun ListScreen(
    filter: TransactionFilter,
    content: ListContent,
    onFilterChange: ((TransactionFilter) -> TransactionFilter) -> Unit,
    onClearFilters: () -> Unit,
    onOpen: (Transaction) -> Unit,
    onAdd: () -> Unit,
) {
    val search = rememberTextFieldState(filter.search)
    ReportText(search) { text -> onFilterChange { it.copy(search = text) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.padding(horizontal = 20.dp)) {
            ScreenHeader(stringResource(R.string.nav_activity))
            if (content != ListContent.Empty) {
                SearchField(search)
            }
        }
        if (content != ListContent.Empty) Filters(filter, onFilterChange)

        when (content) {
            ListContent.Loading -> Unit
            ListContent.Empty -> Message(
                title = stringResource(R.string.list_empty_title),
                body = stringResource(R.string.list_empty_body),
                action = stringResource(R.string.list_empty_action),
                onAction = onAdd,
            )
            ListContent.NoMatch -> Message(
                title = stringResource(R.string.list_no_match_title),
                body = stringResource(R.string.list_no_match_body),
                action = stringResource(R.string.list_clear_filters),
                onAction = {
                    search.clearText()
                    onClearFilters()
                },
            )
            is ListContent.Days -> LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(content.days, key = { it.date.toEpochDay() }) { day -> Day(day, onOpen) }
            }
        }
    }
}

@Composable
private fun SearchField(field: TextFieldState) {
    val colors = AppTheme.colors
    val label = stringResource(R.string.list_search)
    BasicTextField(
        state = field,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.ink),
        lineLimits = TextFieldLineLimits.SingleLine,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        decorator = { innerField ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(colors.card)
                    .heightIn(min = 52.dp)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(painterResource(R.drawable.ic_search), null, Modifier.size(20.dp), tint = colors.muted)
                Box(Modifier.weight(1f)) {
                    if (field.text.isEmpty()) {
                        Text(
                            stringResource(R.string.list_search_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.muted,
                        )
                    }
                    innerField()
                }
                if (field.text.isNotEmpty()) {
                    IconButton(onClick = { field.clearText() }) {
                        Icon(
                            painterResource(R.drawable.ic_close),
                            stringResource(R.string.list_clear_search),
                            Modifier.size(20.dp),
                            tint = colors.ink,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun Filters(filter: TransactionFilter, onChange: ((TransactionFilter) -> TransactionFilter) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (listOf(null) + TransactionType.entries).forEach { type ->
            Chip(
                text = stringResource(type?.label ?: R.string.filter_all),
                selected = filter.type == type,
                onClick = { onChange { it.withType(type) } },
            )
        }
        MenuChip(
            text = stringResource(filter.category?.label ?: R.string.filter_category),
            active = filter.category != null,
            options = listOf(null) + (filter.type?.let(Category::of) ?: Category.entries),
            optionText = { categoryOptionText(it) },
            onSelect = { category -> onChange { it.copy(category = category) } },
        )
        MenuChip(
            text = stringResource(filter.period.label),
            active = filter.period != Period.ALL,
            options = Period.entries,
            optionText = { stringResource(it.label) },
            onSelect = { period -> onChange { it.copy(period = period) } },
        )
    }
}

/** Expenses and income both have an "Other", so the income one says which it is. */
@Composable
private fun categoryOptionText(category: Category?): String = when (category) {
    null -> stringResource(R.string.filter_any_category)
    Category.OTHER_INCOME -> "${stringResource(category.label)} (${stringResource(R.string.type_income)})"
    else -> stringResource(category.label)
}

@Composable
private fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) colors.hero else colors.soft)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) colors.onHero else colors.ink)
    }
}

@Composable
private fun <T> MenuChip(
    text: String,
    active: Boolean,
    options: List<T>,
    optionText: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val colors = AppTheme.colors
    val textColor = if (active) colors.onHero else colors.ink
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(if (active) colors.hero else colors.soft)
                .clickable(role = Role.DropdownList) { open = true }
                .heightIn(min = 48.dp)
                .padding(start = 16.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge, color = textColor)
            Icon(painterResource(R.drawable.ic_expand), null, Modifier.size(20.dp), tint = textColor)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionText(option)) },
                    onClick = {
                        onSelect(option)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun Day(day: DayGroup, onOpen: (Transaction) -> Unit) {
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                dayLabel(day.date),
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted,
                modifier = Modifier.semantics { heading() },
            )
            if (day.spentHalalas > 0) {
                Text(
                    Money.format(day.spentHalalas),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.muted,
                )
            }
        }
        Column(
            Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(colors.card),
        ) {
            day.transactions.forEach { transaction -> TransactionRow(transaction) { onOpen(transaction) } }
        }
    }
}

@Composable
private fun TransactionRow(transaction: Transaction, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val category = stringResource(transaction.category.label)
    val isIncome = transaction.type == TransactionType.INCOME
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CategoryDot(colors.colorOf(transaction.category))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = transaction.note.ifEmpty { category },
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (transaction.note.isNotEmpty()) {
                Text(category, style = MaterialTheme.typography.labelSmall, color = colors.muted)
            }
        }
        Text(
            // The invisible marks keep the plus sign on the left of the number in Arabic.
            text = if (isIncome) "\u2066+${Money.format(transaction.amountHalalas)}\u2069" else Money.format(transaction.amountHalalas),
            style = MaterialTheme.typography.titleMedium,
            color = if (isIncome) colors.link else colors.ink,
        )
    }
}

@Composable
private fun Message(title: String, body: String, action: String, onAction: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = colors.ink, textAlign = TextAlign.Center)
        Text(body, style = MaterialTheme.typography.bodyLarge, color = colors.muted, textAlign = TextAlign.Center)
        PrimaryButton(action, onAction)
    }
}
