package com.alawain.app.domain

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

enum class TransactionType { EXPENSE, INCOME }

/** Saved by name, so renaming one of these needs a database migration. */
enum class Category(val type: TransactionType, val usuallyFixed: Boolean = false) {
    DINING(TransactionType.EXPENSE),
    SHOPPING(TransactionType.EXPENSE),
    TRANSPORT(TransactionType.EXPENSE),
    HOUSING(TransactionType.EXPENSE, usuallyFixed = true),
    BILLS(TransactionType.EXPENSE, usuallyFixed = true),
    HEALTH(TransactionType.EXPENSE),
    LEISURE(TransactionType.EXPENSE),
    EDUCATION(TransactionType.EXPENSE),
    OTHER(TransactionType.EXPENSE),
    SALARY(TransactionType.INCOME),
    FREELANCE(TransactionType.INCOME),
    GIFT(TransactionType.INCOME),
    OTHER_INCOME(TransactionType.INCOME),
    ;

    companion object {
        fun of(type: TransactionType): List<Category> = entries.filter { it.type == type }
    }
}

enum class PaymentMethod { MADA, CREDIT_CARD, CASH, TRANSFER }

/** One expense or income, and one row in the database. */
@Entity(tableName = "transactions", indices = [Index("date")])
data class Transaction(
    /** Zero means "not saved yet": the database then picks the number. */
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    /** Whole halalas (1 riyal = 100), because decimals such as 0.1 lose accuracy when added up. */
    val amountHalalas: Long,
    val category: Category,
    val date: LocalDate,
    val note: String = "",
    val paymentMethod: PaymentMethod? = null,
    val isFixed: Boolean = false,
    /** Orders transactions within the same day. */
    val createdAt: Long,
)
