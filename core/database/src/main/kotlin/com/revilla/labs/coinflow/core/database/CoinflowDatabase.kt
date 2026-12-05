package com.revilla.labs.coinflow.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.revilla.labs.coinflow.core.database.converter.DateConverters
import com.revilla.labs.coinflow.core.database.converter.ModelConverters
import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity

@Database(
    entities = [ExpenseEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(DateConverters::class, ModelConverters::class)
abstract class CoinflowDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao

    abstract fun budgetDao(): BudgetDao

    companion object {
        const val NAME = "coinflow.db"
    }
}
