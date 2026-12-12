package com.revilla.labs.coinflow.core.database.di

import android.content.Context
import androidx.room.Room
import com.revilla.labs.coinflow.core.database.CoinflowDatabase
import com.revilla.labs.coinflow.core.database.dao.BudgetDao
import com.revilla.labs.coinflow.core.database.dao.ExpenseDao
import com.revilla.labs.coinflow.core.database.dao.RecurringExpenseDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CoinflowDatabase =
        Room.databaseBuilder(context, CoinflowDatabase::class.java, CoinflowDatabase.NAME).build()

    @Provides
    fun provideExpenseDao(database: CoinflowDatabase): ExpenseDao = database.expenseDao()

    @Provides
    fun provideBudgetDao(database: CoinflowDatabase): BudgetDao = database.budgetDao()

    @Provides
    fun provideRecurringExpenseDao(database: CoinflowDatabase): RecurringExpenseDao = database.recurringExpenseDao()
}
