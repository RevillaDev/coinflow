package com.revilla.labs.coinflow.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.revilla.labs.coinflow.core.database.converter.DateConverters
import com.revilla.labs.coinflow.core.database.converter.ModelConverters
import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.dao.RecurringExpenseDao
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity

@Database(
    entities = [ExpenseEntity::class, BudgetEntity::class, RecurringExpenseEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@TypeConverters(DateConverters::class, ModelConverters::class)
abstract class CoinflowDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao

    abstract fun budgetDao(): BudgetDao

    abstract fun recurringExpenseDao(): RecurringExpenseDao

    companion object {
        const val NAME = "coinflow.db"
    }
}
