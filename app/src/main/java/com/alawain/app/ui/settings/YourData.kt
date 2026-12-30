package com.alawain.app.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.alawain.app.R
import com.alawain.app.ui.common.SecondaryButton
import com.alawain.app.ui.theme.AppTheme

/** While sample data is showing, deleting is hidden: it would be unclear which data goes. */
@Composable
fun YourData(isSample: Boolean, onShowSample: () -> Unit, onShowOwn: () -> Unit, onDeleteAll: () -> Unit) {
    val colors = AppTheme.colors
    var asking by rememberSaveable { mutableStateOf(false) }
    Text(
        stringResource(if (isSample) R.string.sample_on_hint else R.string.sample_off_hint),
        style = MaterialTheme.typography.bodySmall,
        color = colors.muted,
    )
    if (isSample) {
        SecondaryButton(stringResource(R.string.sample_leave), onShowOwn)
        return
    }
    SecondaryButton(stringResource(R.string.sample_try), onShowSample)
    TextButton(onClick = { asking = true }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.delete_all), color = colors.danger)
    }
    if (asking) {
        AlertDialog(
            onDismissRequest = { asking = false },
            containerColor = colors.card,
            title = { Text(stringResource(R.string.delete_all_title), style = MaterialTheme.typography.titleLarge) },
            text = { Text(stringResource(R.string.delete_all_body), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(
                    onClick = {
                        asking = false
                        onDeleteAll()
                    },
                ) {
                    Text(stringResource(R.string.delete_all_confirm), color = colors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { asking = false }) {
                    Text(stringResource(R.string.action_cancel), color = colors.link)
                }
            },
        )
    }
}
