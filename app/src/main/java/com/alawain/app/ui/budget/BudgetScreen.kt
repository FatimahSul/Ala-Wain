package com.alawain.app.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.BudgetChange
import com.alawain.app.domain.BudgetLevel
import com.alawain.app.domain.BudgetLine
import com.alawain.app.domain.Category
import com.alawain.app.domain.Money
import com.alawain.app.domain.TransactionType
import com.alawain.app.ui.common.AmountBox
import com.alawain.app.ui.common.CycleCard
import com.alawain.app.ui.common.Notice
import com.alawain.app.ui.common.PrimaryButton
import com.alawain.app.ui.common.ScreenHeader
import com.alawain.app.ui.common.colorOf
import com.alawain.app.ui.common.cycleLabel
import com.alawain.app.ui.common.label
import com.alawain.app.ui.theme.AppTheme

@Composable
fun BudgetScreen(state: BudgetUiState?, failed: Boolean, onSetLimit: (Category?, Long?) -> Unit) {
    val colors = AppTheme.colors
    // The scope whose amount is being typed. Saved by name, so rotating the phone keeps the dialog open.
    var editing by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(stringResource(R.string.nav_budget), state?.let { cycleLabel(it.summary.cycle) })
        if (state == null) return@Column
        if (failed) Notice(stringResource(R.string.error_save))

        if (state.totalHalalas == null) {
            NoBudgetYet(onSet = { editing = BudgetChange.TOTAL })
        } else {
            CycleCard(state.summary, state.totalHalalas)
            TextButton(onClick = { editing = BudgetChange.TOTAL }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.budget_edit), color = colors.link)
            }
        }

        Column {
            Text(
                stringResource(R.string.budget_limits),
                style = MaterialTheme.typography.titleLarge,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                stringResource(R.string.budget_limits_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.muted,
            )
        }
        state.categories.forEach { line -> LimitRow(line) { editing = line.category?.name } }
        AddLimit(
            available = Category.of(TransactionType.EXPENSE) - state.categories.mapNotNull { it.category }.toSet(),
            onPick = { editing = it.name },
        )
    }

    editing?.let { scope ->
        val category = Category.entries.firstOrNull { it.name == scope }
        val current = if (category == null) {
            state?.totalHalalas
        } else {
            state?.categories?.firstOrNull { it.category == category }?.limitHalalas
        }
        LimitDialog(
            title = stringResource(category?.label ?: R.string.budget_total),
            current = current,
            onSave = {
                onSetLimit(category, it)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

@Composable
private fun NoBudgetYet(onSet: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(colors.card)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.budget_none_title),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(R.string.budget_none_body),
            style = MaterialTheme.typography.bodyLarge,
            color = colors.muted,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(stringResource(R.string.budget_set), onSet)
    }
}

@Composable
private fun LimitRow(line: BudgetLine, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val category = line.category ?: return
    val isPast = line.level == BudgetLevel.OVER || line.level == BudgetLevel.REACHED
    val statusColor = when (line.level) {
        BudgetLevel.OK -> colors.muted
        BudgetLevel.NEAR -> colors.onInsight
        BudgetLevel.REACHED, BudgetLevel.OVER -> colors.danger
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.card)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(category.label),
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink,
                modifier = Modifier.weight(1f),
            )
            Text(Money.format(line.spentHalalas), style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(
                stringResource(R.string.budget_of, Money.format(line.limitHalalas)),
                style = MaterialTheme.typography.labelMedium,
                color = colors.muted,
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(colors.soft),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((line.spentHalalas.toFloat() / line.limitHalalas).coerceAtMost(1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(if (isPast) colors.danger else colors.colorOf(category)),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (line.level != BudgetLevel.OK) {
                Icon(painterResource(R.drawable.ic_warning), null, Modifier.size(16.dp), tint = statusColor)
            }
            Text(statusText(line), style = MaterialTheme.typography.labelMedium, color = statusColor)
        }
    }
}

@Composable
private fun AddLimit(available: List<Category>, onPick: (Category) -> Unit) {
    if (available.isEmpty()) return
    val colors = AppTheme.colors
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.soft)
                .clickable(role = Role.DropdownList) { open = true }
                .heightIn(min = 52.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                stringResource(R.string.budget_add_limit),
                style = MaterialTheme.typography.labelLarge,
                color = colors.ink,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            available.forEach { category ->
                DropdownMenuItem(
                    text = { Text(stringResource(category.label)) },
                    onClick = {
                        open = false
                        onPick(category)
                    },
                )
            }
        }
    }
}

@Composable
private fun LimitDialog(title: String, current: Long?, onSave: (Long?) -> Unit, onDismiss: () -> Unit) {
    val colors = AppTheme.colors
    val field = rememberTextFieldState(current?.let(Money::toEditable).orEmpty())
    var showProblem by rememberSaveable { mutableStateOf(false) }
    val halalas = Money.toHalalas(field.text.toString())

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AmountBox(field, stringResource(R.string.entry_amount), background = colors.soft)
                if (showProblem && halalas <= 0) Notice(stringResource(R.string.error_amount))
                Text(
                    stringResource(R.string.budget_applies),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.muted,
                )
                if (current != null) {
                    TextButton(onClick = { onSave(null) }) {
                        Text(stringResource(R.string.budget_remove), color = colors.danger)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (halalas > 0) onSave(halalas) else showProblem = true }) {
                Text(stringResource(R.string.action_save), color = colors.link)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel), color = colors.link) }
        },
    )
}
