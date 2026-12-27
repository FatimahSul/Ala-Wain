package com.alawain.app.data

enum class ThemeName { SEA, OLIVE, WINE, LAVENDER, PINK }

enum class Appearance { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val theme: ThemeName = ThemeName.SEA,
    val appearance: Appearance = Appearance.SYSTEM,
)
