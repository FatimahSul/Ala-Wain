package com.alawain.app.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.ui.theme.AppTheme

/** Stands in for a screen until its milestone. Delete this file once the last one is built. */
@Composable
fun UnderConstructionScreen(title: String, action: @Composable () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScreenHeader(title, action)
        Text(
            text = stringResource(R.string.under_construction_title),
            style = MaterialTheme.typography.titleLarge,
            color = AppTheme.colors.ink,
            modifier = Modifier.padding(top = 40.dp),
        )
        Text(
            text = stringResource(R.string.under_construction_body),
            style = MaterialTheme.typography.bodyLarge,
            color = AppTheme.colors.muted,
        )
    }
}
