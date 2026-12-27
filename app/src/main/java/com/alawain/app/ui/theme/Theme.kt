package com.alawain.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.alawain.app.data.AppSettings
import com.alawain.app.data.Appearance

private val LocalPalette = staticCompositionLocalOf<Palette> {
    error("Wrap the screen in AlaWainTheme")
}

object AppTheme {
    val colors: Palette
        @Composable @ReadOnlyComposable
        get() = LocalPalette.current
}

@Composable
@ReadOnlyComposable
fun Appearance.isDark(): Boolean = when (this) {
    Appearance.SYSTEM -> isSystemInDarkTheme()
    Appearance.LIGHT -> false
    Appearance.DARK -> true
}

@Composable
fun AlaWainTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val dark = settings.appearance.isDark()
    val palettes = palettesFor(settings.theme)
    val palette = if (dark) palettes.dark else palettes.light

    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(dark),
            typography = AppTypography,
            content = content,
        )
    }
}

/** Gives ready-made Material parts, such as dialogs and text fields, the same colours. */
private fun Palette.toColorScheme(dark: Boolean) =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = button,
        onPrimary = onButton,
        secondary = link,
        onSecondary = card,
        background = ground,
        onBackground = ink,
        surface = ground,
        onSurface = ink,
        surfaceVariant = soft,
        onSurfaceVariant = muted,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        outline = muted,
        outlineVariant = line,
        error = danger,
        onError = card,
    )
