package com.alawain.app.ui.entry

import com.alawain.app.domain.Category
import com.alawain.app.domain.Money
import com.alawain.app.domain.PaymentMethod
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import java.io.Serializable
import java.time.LocalDate

/** What is typed so far. Serializable, so Android can restore it if it closes the app midway. */
data class EntryForm(
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val category: Category? = null,
    val date: LocalDate,
    val note: String = "",
    val paymentMethod: PaymentMethod? = null,
    val isFixed: Boolean = false,
    /** Once the user sets the switch, picking a category no longer moves it. */
    val fixedChosenByUser: Boolean = false,
) : Serializable {

    val amountHalalas: Long get() = Money.toHalalas(amount)

    fun withType(newType: TransactionType): EntryForm =
        if (newType == type) this else copy(type = newType, category = null, isFixed = false, fixedChosenByUser = false)

    fun withCategory(newCategory: Category): EntryForm = copy(
        category = newCategory,
        isFixed = if (fixedChosenByUser) isFixed else newCategory.usuallyFixed,
    )

    fun problems(): Set<EntryProblem> = buildSet {
        if (amountHalalas <= 0) add(EntryProblem.AMOUNT)
        if (category == null) add(EntryProblem.CATEGORY)
    }

    /** Null while something required is missing. */
    fun toTransaction(id: Long, createdAt: Long): Transaction? {
        if (problems().isNotEmpty()) return null
        val isExpense = type == TransactionType.EXPENSE
        return Transaction(
            id = id,
            type = type,
            amountHalalas = amountHalalas,
            category = category ?: return null,
            date = date,
            note = note.trim(),
            paymentMethod = paymentMethod.takeIf { isExpense },
            isFixed = isFixed && isExpense,
            createdAt = createdAt,
        )
    }

    companion object {
        const val MAX_NOTE_LENGTH = 100
        private const val serialVersionUID = 1L

        fun from(transaction: Transaction) = EntryForm(
            type = transaction.type,
            amount = Money.toEditable(transaction.amountHalalas),
            category = transaction.category,
            date = transaction.date,
            note = transaction.note,
            paymentMethod = transaction.paymentMethod,
            isFixed = transaction.isFixed,
            fixedChosenByUser = true,
        )
    }
}

enum class EntryProblem { AMOUNT, CATEGORY }
