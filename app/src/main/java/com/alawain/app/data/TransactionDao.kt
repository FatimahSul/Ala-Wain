package com.alawain.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.alawain.app.domain.Category
import com.alawain.app.domain.Transaction
import com.alawain.app.domain.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {

    /** Null means "don't filter by this". [notePattern] is a SQL LIKE pattern. */
    @Query(
        """
        SELECT * FROM transactions
        WHERE (:type IS NULL OR type = :type)
          AND (:category IS NULL OR category = :category)
          AND (:from IS NULL OR date >= :from)
          AND (:to IS NULL OR date <= :to)
          AND (:notePattern IS NULL OR note LIKE :notePattern ESCAPE '\')
        ORDER BY date DESC, createdAt DESC, id DESC
        """,
    )
    fun observe(
        type: TransactionType?,
        category: Category?,
        from: LocalDate?,
        to: LocalDate?,
        notePattern: String?,
    ): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC, id DESC LIMIT :limit")
    fun observeLatest(limit: Int): Flow<List<Transaction>>

    /** Null while nothing is recorded. */
    @Query("SELECT MIN(date) FROM transactions")
    fun observeFirstDate(): Flow<LocalDate?>

    @Query("SELECT EXISTS(SELECT 1 FROM transactions)")
    fun observeHasAny(): Flow<Boolean>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun find(id: Long): Transaction?

    @Upsert
    suspend fun save(transaction: Transaction)

    @Insert
    suspend fun saveAll(transactions: List<Transaction>)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}
