package com.alawain.app

import android.database.SQLException
import com.alawain.app.data.TransactionDao
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Keeps transactions in a list. The real queries are tested on an emulator in TransactionDaoTest. */
class FakeTransactionDao : TransactionDao {
    val rows = MutableStateFlow<List<Transaction>>(emptyList())
    var isBroken = false
    var saveCount = 0

    override fun observe(
        type: TransactionType?,
        category: Category?,
        from: LocalDate?,
        to: LocalDate?,
        notePattern: String?,
    ): Flow<List<Transaction>> = rows.map { all ->
        all.filter { type == null || it.type == type }
            .filter { category == null || it.category == category }
            .filter { from == null || it.date >= from }
            .filter { to == null || it.date <= to }
            .filter { notePattern == null || it.note.contains(notePattern.trim('%')) }
            .sortedByDescending { it.date }
    }

    override fun observeLatest(limit: Int): Flow<List<Transaction>> =
        rows.map { all -> all.sortedByDescending { it.date }.take(limit) }

    override fun observeFirstDate(): Flow<LocalDate?> = rows.map { all -> all.minOfOrNull { it.date } }

    override fun observeHasAny(): Flow<Boolean> = rows.map { it.isNotEmpty() }

    override suspend fun find(id: Long): Transaction? = rows.value.firstOrNull { it.id == id }

    override suspend fun save(transaction: Transaction) {
        if (isBroken) throw SQLException("disk full")
        saveCount++
        val id = if (transaction.id == 0L) (rows.value.maxOfOrNull { it.id } ?: 0) + 1 else transaction.id
        rows.value = rows.value.filter { it.id != id } + transaction.copy(id = id)
    }

    override suspend fun saveAll(transactions: List<Transaction>) = transactions.forEach { save(it) }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }

    override suspend fun delete(transaction: Transaction) {
        if (isBroken) throw SQLException("disk full")
        rows.value = rows.value.filter { it.id != transaction.id }
    }
}
