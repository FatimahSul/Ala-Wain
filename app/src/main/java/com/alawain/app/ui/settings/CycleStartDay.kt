package com.alawain.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.domain.Cycle
import com.alawain.app.ui.theme.AppTheme

private const val DAYS_PER_ROW = 7

@Composable
fun CycleStartDay(day: Int, onChange: (Int) -> Unit) {
    val colors = AppTheme.colors
    var open by rememberSaveable { mutableStateOf(false) }
    Text(
        stringResource(R.string.settings_cycle_hint),
        style = MaterialTheme.typography.bodySmall,
        color = colors.muted,
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.soft)
            .clickable(role = Role.Button) { open = true }
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            stringResource(R.string.settings_cycle_day, day),
            style = MaterialTheme.typography.titleMedium,
            color = colors.ink,
        )
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(stringResource(R.string.settings_cycle), style = MaterialTheme.typography.titleLarge) },
            text = {
                Box(Modifier.verticalScroll(rememberScrollState())) {
                    DayGrid(day) {
                        onChange(it)
                        open = false
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { open = false }) {
                    Text(stringResource(R.string.action_cancel), color = colors.link)
                }
            },
            containerColor = colors.card,
        )
    }
}

@Composable
fun DayGrid(selected: Int, onSelect: (Int) -> Unit) {
    val colors = AppTheme.colors
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Cycle.START_DAYS.chunked(DAYS_PER_ROW).forEach { week ->
            Row {
                week.forEach { day ->
                    val isSelected = day == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) colors.hero else colors.card)
                            .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(day) })
                            .heightIn(min = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "$day",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isSelected) colors.onHero else colors.ink,
                        )
                    }
                }
            }
        }
        Text(
            stringResource(R.string.settings_cycle_limit),
            style = MaterialTheme.typography.bodySmall,
            color = colors.muted,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
