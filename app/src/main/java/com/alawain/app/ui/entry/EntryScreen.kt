package com.alawain.app.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawain.app.R
import com.alawain.app.domain.Category
import com.alawain.app.domain.PaymentMethod
import com.alawain.app.domain.TransactionType
import com.alawain.app.ui.common.AmountInput
import com.alawain.app.ui.common.CategoryDot
import com.alawain.app.ui.common.Notice
import com.alawain.app.ui.common.PrimaryButton
import com.alawain.app.ui.common.ReportText
import com.alawain.app.ui.common.SegmentedChoice
import com.alawain.app.ui.common.SwitchRow
import com.alawain.app.ui.common.colorOf
import com.alawain.app.ui.common.dayLabel
import com.alawain.app.ui.common.label
import com.alawain.app.ui.theme.AppTheme
import java.time.LocalDate

/** Adds a transaction, or edits one. The save button stays above the keyboard. */
@Composable
fun EntryScreen(
    state: EntryUiState,
    onEdit: ((EntryForm) -> EntryForm) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.ground),
    ) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .background(colors.hero)
                .windowInsetsTopHeight(WindowInsets.statusBars),
        )
        // The fields take their first text once, so they wait until it is there.
        if (state.isLoading) return@Column
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(Modifier.background(colors.hero)) {
                AmountHeader(state, onEdit, onCancel)
                Details(state, onEdit, onDelete)
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.failure != null) {
                Notice(
                    stringResource(
                        when (state.failure) {
                            EntryFailure.SAVE -> R.string.error_save
                            EntryFailure.DELETE -> R.string.error_delete
                        },
                    ),
                )
            }
            PrimaryButton(
                text = stringResource(if (state.isEditing) R.string.entry_save_changes else R.string.entry_save),
                onClick = onSave,
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AmountHeader(
    state: EntryUiState,
    onEdit: ((EntryForm) -> EntryForm) -> Unit,
    onCancel: () -> Unit,
) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SegmentedChoice(
                options = TransactionType.entries,
                selected = state.form.type,
                label = { stringResource(it.label) },
                onSelect = { type -> onEdit { it.withType(type) } },
                modifier = Modifier.weight(1f),
                trackColor = lerp(colors.hero, Color.Black, 0.25f),
                textColor = colors.onHero,
                selectedColor = colors.onHero,
                selectedTextColor = colors.hero,
            )
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.action_cancel), color = colors.onHero)
            }
        }
        Text(
            text = stringResource(if (state.isEditing) R.string.entry_edit else R.string.entry_new),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onHeroMuted,
            modifier = Modifier.semantics { heading() },
        )
        AmountField(
            initial = state.form.amount,
            focusAtStart = !state.isEditing,
            onChange = { amount -> onEdit { it.copy(amount = amount) } },
        )
        if (EntryProblem.AMOUNT in state.problems) Notice(stringResource(R.string.error_amount))
    }
}

@Composable
private fun AmountField(initial: String, focusAtStart: Boolean, onChange: (String) -> Unit) {
    val colors = AppTheme.colors
    val label = stringResource(R.string.entry_amount)
    val field = rememberTextFieldState(initial)
    ReportText(field, onChange)
    val focus = remember { FocusRequester() }
    var focusPending by rememberSaveable { mutableStateOf(focusAtStart) }
    LaunchedEffect(Unit) {
        if (focusPending) {
            focus.requestFocus()
            focusPending = false
        }
    }
    // Long amounts shrink so they stay on one line.
    val size = if (field.text.length > 6) 38.sp else 60.sp
    val style = MaterialTheme.typography.displaySmall.copy(fontSize = size, lineHeight = 68.sp)

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BasicTextField(
            state = field,
            inputTransformation = AmountInput,
            textStyle = style.copy(color = colors.onHero),
            cursorBrush = SolidColor(colors.onHero),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus)
                .semantics { contentDescription = label },
            decorator = { innerField ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (field.text.isEmpty()) Text("0", style = style, color = colors.onHeroMuted)
                    innerField()
                }
            },
        )
        Text(
            text = stringResource(R.string.currency),
            style = MaterialTheme.typography.titleLarge,
            color = colors.onHero,
        )
    }
}

@Composable
private fun Details(
    state: EntryUiState,
    onEdit: ((EntryForm) -> EntryForm) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = AppTheme.colors
    val form = state.form
    val isExpense = form.type == TransactionType.EXPENSE
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(colors.ground)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(if (isExpense) R.string.entry_where_to else R.string.entry_where_from),
            style = MaterialTheme.typography.headlineMedium,
            color = colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (EntryProblem.CATEGORY in state.problems) Notice(stringResource(R.string.error_category))
        CategoryGrid(form.type, form.category) { category -> onEdit { it.withCategory(category) } }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateTile(form.date, Modifier.weight(1f)) { date -> onEdit { it.copy(date = date) } }
            if (isExpense) {
                PaymentTile(form.paymentMethod, Modifier.weight(1f)) { method ->
                    onEdit { it.copy(paymentMethod = method) }
                }
            }
        }
        NoteField(form.note) { note -> onEdit { it.copy(note = note) } }
        if (isExpense) {
            SwitchRow(
                title = stringResource(R.string.entry_fixed),
                hint = stringResource(R.string.entry_fixed_hint),
                checked = form.isFixed,
                onChange = { fixed -> onEdit { it.copy(isFixed = fixed, fixedChosenByUser = true) } },
            )
        }
        if (state.isEditing) {
            TextButton(onClick = onDelete, enabled = !state.isBusy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.entry_delete), color = colors.danger)
            }
        }
    }
}

@Composable
private fun CategoryGrid(type: TransactionType, selected: Category?, onSelect: (Category) -> Unit) {
    // Three columns would break words in half when the phone's text is enlarged.
    val columns = if (LocalDensity.current.fontScale > 1.3f) 2 else 3
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Category.of(type).chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { category ->
                    CategoryOption(category, category == selected, Modifier.weight(1f)) { onSelect(category) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun CategoryOption(category: Category, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.hero else colors.card)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
    ) {
        if (!selected) CategoryDot(colors.colorOf(category))
        Text(
            text = stringResource(category.label),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            color = if (selected) colors.onHero else colors.ink,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DateTile(date: LocalDate, modifier: Modifier, onChange: (LocalDate) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Tile(
        label = stringResource(R.string.entry_when),
        value = dayLabel(date, withWeekday = false),
        modifier = modifier,
        onClick = { open = true },
    )
    if (open) {
        PastDatePicker(
            date = date,
            onPick = {
                onChange(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

@Composable
private fun PaymentTile(method: PaymentMethod?, modifier: Modifier, onChange: (PaymentMethod?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Tile(
            label = stringResource(R.string.entry_paid_with),
            value = stringResource(method?.label ?: R.string.payment_none),
            modifier = Modifier.fillMaxWidth(),
            onClick = { open = true },
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            (PaymentMethod.entries + null).forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option?.label ?: R.string.payment_none)) },
                    onClick = {
                        onChange(option)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun Tile(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(colors.soft)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 62.dp)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.muted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = colors.ink)
    }
}

@Composable
private fun NoteField(initial: String, onChange: (String) -> Unit) {
    val colors = AppTheme.colors
    val field = rememberTextFieldState(initial)
    ReportText(field, onChange)
    val label = stringResource(R.string.entry_note)
    BasicTextField(
        state = field,
        inputTransformation = InputTransformation.maxLengthTrim(EntryForm.MAX_NOTE_LENGTH),
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.ink),
        lineLimits = TextFieldLineLimits.SingleLine,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = label },
        decorator = { innerField ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.card)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = colors.muted)
                Box {
                    if (field.text.isEmpty()) {
                        Text(
                            stringResource(R.string.entry_note_hint),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.muted,
                        )
                    }
                    innerField()
                }
            }
        },
    )
}
