package com.alawain.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.ui.theme.AppTheme

/** Stays on every tab, so invented numbers are never taken for real ones. */
@Composable
fun SampleBanner(onLeave: () -> Unit) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.insight)
            .padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.sample_banner),
            style = MaterialTheme.typography.labelLarge,
            color = colors.onInsight,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onLeave) {
            Text(
                stringResource(R.string.sample_leave),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onInsight,
            )
        }
    }
}
