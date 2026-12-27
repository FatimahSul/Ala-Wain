package com.alawain.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.alawain.app.R

private val Almarai = FontFamily(
    Font(R.font.almarai_regular, FontWeight.Normal),
    Font(R.font.almarai_bold, FontWeight.Bold),
    Font(R.font.almarai_extrabold, FontWeight.ExtraBold),
)

@OptIn(ExperimentalTextApi::class)
private val Baloo = FontFamily(
    Font(
        R.font.baloo_bhaijaan_2,
        FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800)),
    ),
)

private fun baloo(size: Int, line: Int) =
    TextStyle(fontFamily = Baloo, fontWeight = FontWeight.ExtraBold, fontSize = size.sp, lineHeight = line.sp)

private fun almarai(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Almarai, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

val AppTypography = Typography(
    displaySmall = almarai(46, 52, FontWeight.ExtraBold),
    headlineMedium = baloo(26, 34),
    titleLarge = baloo(20, 28),
    titleMedium = almarai(15, 22, FontWeight.ExtraBold),
    bodyLarge = almarai(15, 25),
    bodyMedium = almarai(14, 23),
    bodySmall = almarai(13, 21),
    labelLarge = almarai(14, 20, FontWeight.Bold),
    labelMedium = almarai(13, 18),
    labelSmall = almarai(12, 16),
)
