package com.alawain.app.ui.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alawain.app.R
import com.alawain.app.domain.Money
import com.alawain.app.ui.common.AmountBox
import com.alawain.app.ui.common.Notice
import com.alawain.app.ui.common.PrimaryButton
import com.alawain.app.ui.common.SegmentedChoice
import com.alawain.app.ui.settings.AppLanguage
import com.alawain.app.ui.settings.DayGrid
import com.alawain.app.ui.settings.label
import com.alawain.app.ui.theme.AppTheme

private const val FIRST_DAY = 1
private const val COMMON_PAYDAY = 27

/** Shown once, on the first launch. Everything typed here survives switching the language. */
@Composable
fun SetupScreen(
    startDay: Int,
    failed: Boolean,
    onFinish: (startDay: Int, budgetHalalas: Long?) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit = AppLanguage::apply,
) {
    val colors = AppTheme.colors
    var day by rememberSaveable { mutableIntStateOf(startDay) }
    val budget = rememberTextFieldState()
    var showProblem by rememberSaveable { mutableStateOf(false) }
    val halalas = Money.toHalalas(budget.text.toString())

    Column(
        Modifier
            .fillMaxSize()
            .background(colors.hero)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Box(
            Modifier
                .weight(1f)
                .background(colors.ground),
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .background(colors.hero),
            ) {
                Welcome()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(colors.ground)
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    Question(stringResource(R.string.settings_language)) {
                        SegmentedChoice(
                            options = AppLanguage.entries,
                            selected = AppLanguage.of(LocalConfiguration.current.locales[0]),
                            label = { stringResource(it.label) },
                            onSelect = onLanguageChange,
                        )
                    }
                    Question(stringResource(R.string.setup_start)) {
                        StartDayChoice(day) { day = it }
                    }
                    Question(stringResource(R.string.setup_budget)) {
                        AmountBox(budget, stringResource(R.string.setup_budget), background = colors.card)
                        if (showProblem && halalas <= 0) Notice(stringResource(R.string.setup_missing))
                        Text(
                            stringResource(R.string.setup_later),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.muted,
                        )
                    }
                }
            }
        }
        Column(
            Modifier
                .background(colors.ground)
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (failed) Notice(stringResource(R.string.error_save))
            PrimaryButton(
                text = stringResource(R.string.setup_go),
                onClick = { if (halalas > 0) onFinish(day, halalas) else showProblem = true },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = { onFinish(day, null) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.setup_skip), color = colors.link)
            }
        }
    }
}

@Composable
private fun Welcome() {
    val colors = AppTheme.colors
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 24.dp)) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 50.sp, lineHeight = 64.sp),
            color = colors.onHero,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            stringResource(R.string.setup_tagline),
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
            color = colors.onHeroMuted,
        )
    }
}

@Composable
private fun Question(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = AppTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun StartDayChoice(day: Int, onChange: (Int) -> Unit) {
    val isPayday = day != FIRST_DAY
    SegmentedChoice(
        options = listOf(false, true),
        selected = isPayday,
        label = { stringResource(if (it) R.string.setup_payday else R.string.setup_first) },
        onSelect = { payday -> onChange(if (payday) COMMON_PAYDAY else FIRST_DAY) },
    )
    if (isPayday) DayGrid(day, onChange)
}
