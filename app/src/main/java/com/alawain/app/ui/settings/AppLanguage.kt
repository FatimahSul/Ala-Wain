package com.alawain.app.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

enum class AppLanguage(val tag: String) {
    ARABIC("ar"),
    ENGLISH("en"),
    ;

    /** Android stores the choice and redraws the app in the new language and direction. */
    fun apply() = AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))

    companion object {
        /** The app only speaks two languages, so any other phone language shows English. */
        fun of(locale: Locale): AppLanguage = if (locale.language == ARABIC.tag) ARABIC else ENGLISH
    }
}
