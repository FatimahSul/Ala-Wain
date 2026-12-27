package com.alawain.app.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.alawain.app.R
import com.alawain.app.data.AppSettings
import com.alawain.app.data.Appearance
import com.alawain.app.data.ThemeName
import com.alawain.app.ui.common.ScreenHeader
import com.alawain.app.ui.theme.AppTheme
import com.alawain.app.ui.theme.isDark
import com.alawain.app.ui.theme.palettesFor

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onThemeChange: (ThemeName) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
    onDone: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit = AppLanguage::apply,
) {
    val colors = AppTheme.colors
    val language = AppLanguage.of(LocalConfiguration.current.locales[0])

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader(stringResource(R.string.settings_title)) {
            TextButton(onClick = onDone) {
                Text(stringResource(R.string.action_done), color = colors.link)
            }
        }

        SettingsCard(R.string.settings_theme) {
            Row(modifier = Modifier.selectableGroup()) {
                ThemeName.entries.forEach { theme ->
                    ThemeOption(
                        theme = theme,
                        dark = settings.appearance.isDark(),
                        selected = theme == settings.theme,
                        onClick = { onThemeChange(theme) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        SettingsCard(R.string.settings_appearance) {
            SegmentedChoice(
                options = Appearance.entries,
                selected = settings.appearance,
                label = { stringResource(it.label) },
                onSelect = onAppearanceChange,
            )
        }

        SettingsCard(R.string.settings_language) {
            SegmentedChoice(
                options = AppLanguage.entries,
                selected = language,
                label = { stringResource(it.label) },
                onSelect = onLanguageChange,
            )
        }

        Text(
            text = stringResource(R.string.settings_privacy),
            style = MaterialTheme.typography.bodySmall,
            color = colors.ink,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.soft)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SettingsCard(@StringRes title: Int, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(AppTheme.colors.card)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
            color = AppTheme.colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun ThemeOption(
    theme: ThemeName,
    dark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val preview = palettesFor(theme).let { if (dark) it.dark else it.light }
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier
                .width(52.dp)
                .height(64.dp)
                .clip(shape)
                .background(preview.ground)
                .border(if (selected) 3.dp else 1.dp, if (selected) colors.ink else colors.line, shape)
                .padding(7.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(7.dp)).background(preview.hero))
            Box(Modifier.fillMaxWidth().weight(0.8f).clip(RoundedCornerShape(6.dp)).background(preview.dining))
        }
        Text(
            text = stringResource(theme.label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
) {
    val colors = AppTheme.colors
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.soft)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(if (isSelected) colors.hero else colors.soft)
                    .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(option) })
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label(option),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) colors.onHero else colors.ink,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@get:StringRes
private val ThemeName.label: Int
    get() = when (this) {
        ThemeName.SEA -> R.string.theme_sea
        ThemeName.OLIVE -> R.string.theme_olive
        ThemeName.WINE -> R.string.theme_wine
        ThemeName.LAVENDER -> R.string.theme_lavender
        ThemeName.PINK -> R.string.theme_pink
    }

@get:StringRes
private val Appearance.label: Int
    get() = when (this) {
        Appearance.SYSTEM -> R.string.appearance_system
        Appearance.LIGHT -> R.string.appearance_light
        Appearance.DARK -> R.string.appearance_dark
    }

@get:StringRes
private val AppLanguage.label: Int
    get() = when (this) {
        AppLanguage.ARABIC -> R.string.language_arabic
        AppLanguage.ENGLISH -> R.string.language_english
    }
