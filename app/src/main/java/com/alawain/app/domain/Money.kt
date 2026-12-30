package com.alawain.app.domain

import java.util.Locale

/** Reads and writes amounts. Everything in between is whole halalas. */
object Money {
    private const val MAX_RIYAL_DIGITS = 8
    private val typedAmount = Regex("""\d{0,$MAX_RIYAL_DIGITS}(\.\d{0,2})?""")

    /**
     * Turns what was typed into plain digits with one dot, accepting Arabic digits too.
     * Returns null when it can't be an amount, so the field ignores that change instead of guessing.
     */
    fun clean(typed: String): String? {
        val plain = typed.trim().map { char ->
            when (char) {
                in '٠'..'٩' -> '0' + (char - '٠')
                in '۰'..'۹' -> '0' + (char - '۰')
                ',', '٫', '،' -> '.'
                else -> char
            }
        }.joinToString("")
        return plain.takeIf { typedAmount.matches(it) }
    }

    fun toHalalas(cleaned: String): Long {
        val riyals = cleaned.substringBefore('.').ifEmpty { "0" }.toLong()
        val halalas = cleaned.substringAfter('.', "").padEnd(2, '0').toLong()
        return riyals * 100 + halalas
    }

    /** 150000 becomes "1,500" and 4550 becomes "45.50". */
    fun format(halalas: Long): String =
        if (halalas % 100 == 0L) {
            String.format(Locale.US, "%,d", halalas / 100)
        } else {
            String.format(Locale.US, "%,d.%02d", halalas / 100, halalas % 100)
        }

    /** The nearest whole riyal, for estimates and tight places where halalas say nothing. */
    fun formatRounded(halalas: Long): String = String.format(Locale.US, "%,d", (halalas + 50) / 100)

    /** For what can still be spent, where rounding up would promise money that isn't there. */
    fun formatRoundedDown(halalas: Long): String = String.format(Locale.US, "%,d", halalas / 100)

    /** The same amount without commas, ready to edit. */
    fun toEditable(halalas: Long): String = format(halalas).replace(",", "")
}
