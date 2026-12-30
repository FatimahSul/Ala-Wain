package com.alawain.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.alawain.app.domain.BudgetChange
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets")
    fun observeAll(): Flow<List<BudgetChange>>

    /**
     * Also removes later changes, which can exist after the start day moves back. The newest choice wins.
     * A new limit may announce its thresholds again.
     */
    @Transaction
    suspend fun replaceFrom(change: BudgetChange) {
        deleteFrom(change.scope, change.effectiveFrom)
        insert(change)
        forgetAlertsFrom(change.scope, change.effectiveFrom)
    }

    @Query("DELETE FROM budgets WHERE scope = :scope AND effectiveFrom >= :date")
    suspend fun deleteFrom(scope: String, date: LocalDate)

    @Insert
    suspend fun insert(change: BudgetChange)

    @Query("DELETE FROM sent_alerts WHERE scope = :scope AND cycleStart >= :date")
    suspend fun forgetAlertsFrom(scope: String, date: LocalDate)

    @Query("SELECT * FROM sent_alerts WHERE cycleStart = :cycleStart")
    suspend fun sentAlerts(cycleStart: LocalDate): List<SentAlert>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun rememberAlerts(alerts: List<SentAlert>)

    @Query("DELETE FROM budgets")
    suspend fun deleteAllBudgets()

    @Query("DELETE FROM sent_alerts")
    suspend fun deleteAllAlerts()
}
