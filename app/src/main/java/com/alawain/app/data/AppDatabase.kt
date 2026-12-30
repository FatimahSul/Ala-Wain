package com.alawain.app.data

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.alawain.app.domain.BudgetChange
import com.alawain.app.domain.Transaction
import java.time.LocalDate

/** Raising the version needs a migration. Never delete and rebuild: this is the user's only copy. */
@Database(
    entities = [Transaction::class, BudgetChange::class, SentAlert::class],
    version = 2,
    // Version 2 only adds two empty tables, so Room can write that migration itself.
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        const val FILE_NAME = "alawain.db"
        const val SAMPLE_FILE_NAME = "alawain-sample.db"
    }
}

/** Stores a date as a day number, which sorts and compares correctly. */
class DateConverter {
    @TypeConverter
    fun toDate(day: Long?): LocalDate? = day?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun toDay(date: LocalDate?): Long? = date?.toEpochDay()
}
