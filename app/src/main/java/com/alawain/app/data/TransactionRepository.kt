package com.alawain.app.data

import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionFilter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

/**
 * The only place the rest of the app reads and saves transactions.
 *
 * @param source the database in use, which changes when the user looks at sample data. Every list follows it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TransactionRepository(private val source: Flow<TransactionDao>) {

    constructor(dao: TransactionDao) : this(flowOf(dao))

    val hasAny: Flow<Boolean> = source.flatMapLatest { it.observeHasAny() }

    /** Sends a new list whenever a transaction changes. */
    fun observe(filter: TransactionFilter, today: LocalDate, cycleStartDay: Int): Flow<List<Transaction>> {
        val cycle = filter.period.cycle(today, cycleStartDay)
        return source.flatMapLatest { dao ->
            dao.observe(
                type = filter.type,
                category = filter.category,
                from = cycle?.start,
                to = cycle?.end,
                notePattern = containsPattern(filter.search),
            )
        }
    }

    fun observeBetween(from: LocalDate, to: LocalDate): Flow<List<Transaction>> = source.flatMapLatest { dao ->
        dao.observe(type = null, category = null, from = from, to = to, notePattern = null)
    }

    fun observeLatest(limit: Int): Flow<List<Transaction>> = source.flatMapLatest { it.observeLatest(limit) }

    /** Null while nothing is recorded. */
    val firstDate: Flow<LocalDate?> = source.flatMapLatest { it.observeFirstDate() }

    suspend fun find(id: Long): Transaction? = source.first().find(id)

    /** Adds a new transaction, updates an existing one, or brings back a deleted one. */
    suspend fun save(transaction: Transaction) = source.first().save(transaction)

    suspend fun delete(transaction: Transaction) = source.first().delete(transaction)
}

/** In LIKE, % and _ mean "anything", so typed ones are escaped to be searched as they are. */
internal fun containsPattern(search: String): String? {
    val text = search.trim().ifEmpty { return null }
    return "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%"
}
