package com.alawain.app.data

enum class ThemeName { SEA, OLIVE, WINE, LAVENDER, PINK }

enum class Appearance { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val theme: ThemeName = ThemeName.SEA,
    val appearance: Appearance = Appearance.SYSTEM,
    /** The day of the month the budget starts again, usually payday. */
    val cycleStartDay: Int = 1,
    val budgetAlerts: Boolean = true,
    /** False until the first-launch screen is done. */
    val setupDone: Boolean = false,
    /** True while the user looks at invented data instead of their own. */
    val sampleData: Boolean = false,
)
