package com.alawain.app.ui.common

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.byValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import com.alawain.app.domain.Money

/** Tells the view model what a field says. The field itself owns its text, so fast typing is never lost. */
@Composable
fun ReportText(field: TextFieldState, onChange: (String) -> Unit) {
    val report by rememberUpdatedState(onChange)
    LaunchedEffect(field) {
        snapshotFlow { field.text.toString() }.collect { report(it) }
    }
}

/** Keeps an amount valid while it is typed, and ignores a change that would break it. */
val AmountInput: InputTransformation = InputTransformation.byValue { current, proposed ->
    Money.clean(proposed.toString()) ?: current
}
