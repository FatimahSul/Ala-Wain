package com.alawain.app.domain

import java.time.LocalDate
import kotlin.math.roundToInt

/** What a sample transaction is for. The words come from the text files, in the user's language. */
enum class SampleNote {
    LUNCH, DINNER, COFFEE, GROCERIES, FUEL, TAXI, RENT, ELECTRICITY, INTERNET,
    CLOTHES, GIFT, CINEMA, PHARMACY, COURSE, BOOK, DESIGN_WORK,
}

/**
 * An invented person's last six cycles, so a new user can see the app full.
 * The same day always gives the same numbers, and nothing is dated after today.
 */
object SampleData {
    const val BUDGET_HALALAS = 5_000_00L
    const val DINING_LIMIT_HALALAS = 900_00L

    private class Item(
        val day: Int,
        val category: Category,
        val riyals: Int,
        val note: SampleNote? = null,
        val paidWith: PaymentMethod? = PaymentMethod.MADA,
    )

    private val everyCycle = listOf(
        Item(1, Category.SALARY, 9000, paidWith = null),
        Item(1, Category.HOUSING, 2000, SampleNote.RENT, PaymentMethod.TRANSFER),
        Item(1, Category.DINING, 22, SampleNote.COFFEE),
        Item(2, Category.OTHER, 185, SampleNote.GROCERIES),
        Item(3, Category.TRANSPORT, 95, SampleNote.FUEL),
        Item(3, Category.DINING, 64, SampleNote.LUNCH),
        Item(4, Category.SHOPPING, 210, SampleNote.CLOTHES, PaymentMethod.CREDIT_CARD),
        Item(5, Category.BILLS, 340, SampleNote.ELECTRICITY, PaymentMethod.TRANSFER),
        Item(6, Category.DINING, 118, SampleNote.DINNER, PaymentMethod.CREDIT_CARD),
        Item(7, Category.LEISURE, 75, SampleNote.CINEMA),
        Item(8, Category.BILLS, 230, SampleNote.INTERNET, PaymentMethod.TRANSFER),
        Item(8, Category.DINING, 48, SampleNote.LUNCH),
        Item(9, Category.HEALTH, 62, SampleNote.PHARMACY),
        Item(10, Category.TRANSPORT, 90, SampleNote.FUEL),
        Item(11, Category.DINING, 26, SampleNote.COFFEE, PaymentMethod.CASH),
        Item(12, Category.OTHER, 160, SampleNote.GROCERIES),
        Item(13, Category.DINING, 86, SampleNote.LUNCH),
        Item(14, Category.EDUCATION, 150, SampleNote.COURSE, PaymentMethod.CREDIT_CARD),
        Item(15, Category.TRANSPORT, 35, SampleNote.TAXI),
        Item(16, Category.DINING, 132, SampleNote.DINNER, PaymentMethod.CREDIT_CARD),
        Item(17, Category.SHOPPING, 145, SampleNote.GIFT),
        Item(18, Category.TRANSPORT, 92, SampleNote.FUEL),
        Item(19, Category.DINING, 24, SampleNote.COFFEE),
        Item(20, Category.OTHER, 140, SampleNote.GROCERIES),
        Item(21, Category.LEISURE, 80, SampleNote.CINEMA),
        Item(22, Category.DINING, 70, SampleNote.LUNCH),
        Item(23, Category.EDUCATION, 58, SampleNote.BOOK),
        Item(24, Category.TRANSPORT, 90, SampleNote.FUEL),
        Item(25, Category.DINING, 96, SampleNote.DINNER),
        Item(26, Category.SHOPPING, 120, SampleNote.CLOTHES),
        Item(27, Category.DINING, 30, SampleNote.COFFEE, PaymentMethod.CASH),
        Item(28, Category.OTHER, 90, SampleNote.GROCERIES),
    )
    private val sideJob = Item(12, Category.FREELANCE, 1200, SampleNote.DESIGN_WORK, paidWith = null)

    /** How each cycle's spending differs from the list above, the current one first. */
    private val spendingLevels = listOf(1.0, 0.96, 1.1, 0.88, 1.04, 0.93)

    /** Dining runs away this time and shopping calms down, so there is something to notice. */
    private val currentChanges = mapOf(Category.DINING to 1.45, Category.SHOPPING to 0.7)

    /** The first day the sample budget applies from. */
    fun firstDay(cycle: Cycle): LocalDate = Analytics.cyclesUpTo(cycle).last().start

    fun transactions(cycle: Cycle, today: LocalDate, notes: Map<SampleNote, String>): List<Transaction> =
        Analytics.cyclesUpTo(cycle).flatMapIndexed { age, each ->
            val items = if (age % 2 == 1) everyCycle + sideJob else everyCycle
            items.mapIndexed { index, item ->
                val date = each.start.plusDays(item.day - 1L)
                Transaction(
                    type = item.category.type,
                    amountHalalas = item.riyalsIn(age) * 100L,
                    category = item.category,
                    date = date,
                    note = item.note?.let { notes[it] }.orEmpty(),
                    paymentMethod = item.paidWith,
                    isFixed = item.category.usuallyFixed,
                    createdAt = index.toLong(),
                )
            }
        }.filter { it.date <= today }

    private fun Item.riyalsIn(age: Int): Int {
        if (category.type == TransactionType.INCOME || category.usuallyFixed) return riyals
        val change = if (age == 0) currentChanges[category] ?: 1.0 else 1.0
        return (riyals * spendingLevels[age] * change).roundToInt()
    }
}
