package com.alawain.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.alawain.app.data.ThemeName
import org.junit.Assert.assertEquals
import org.junit.Test

/** WCAG AA asks for a contrast of 4.5 between text and what is behind it. */
class PaletteContrastTest {

    @Test
    fun `text is readable in all ten palettes`() {
        val failures = ThemeName.entries.flatMap { theme ->
            val palettes = palettesFor(theme)
            check("$theme light", palettes.light) + check("$theme dark", palettes.dark)
        }
        assertEquals(emptyList<String>(), failures)
    }

    private fun check(name: String, p: Palette): List<String> = listOf(
        "ink on ground" to (p.ink to p.ground),
        "ink on card" to (p.ink to p.card),
        "ink on soft" to (p.ink to p.soft),
        "muted on ground" to (p.muted to p.ground),
        "muted on card" to (p.muted to p.card),
        "muted on soft" to (p.muted to p.soft),
        "link on ground" to (p.link to p.ground),
        "link on card" to (p.link to p.card),
        "onHero on hero" to (p.onHero to p.hero),
        "onHeroMuted on hero" to (p.onHeroMuted to p.hero),
        "onButton on button" to (p.onButton to p.button),
        "onHousing on housing" to (p.onHousing to p.housing),
        "onCategory on dining" to (p.onCategory to p.dining),
        "onCategory on shopping" to (p.onCategory to p.shopping),
        "onCategory on transport" to (p.onCategory to p.transport),
        "onCategory on other" to (p.onCategory to p.other),
        "onDeepCategory on bills" to (p.onDeepCategory to p.bills),
        "onDeepCategory on health" to (p.onDeepCategory to p.health),
        "onDeepCategory on leisure" to (p.onDeepCategory to p.leisure),
        "onDeepCategory on education" to (p.onDeepCategory to p.education),
        "ink on goodNews" to (p.ink to p.goodNews),
        "onInsight on insight" to (p.onInsight to p.insight),
        "onInsight on card" to (p.onInsight to p.card),
        "danger on ground" to (p.danger to p.ground),
        "danger on card" to (p.danger to p.card),
    ).mapNotNull { (label, pair) ->
        val ratio = contrast(pair.first, pair.second)
        if (ratio < 4.5f) "$name, $label: ${"%.2f".format(ratio)}" else null
    }

    private fun contrast(a: Color, b: Color): Float {
        val (dark, light) = listOf(a.luminance(), b.luminance()).sorted()
        return (light + 0.05f) / (dark + 0.05f)
    }
}
