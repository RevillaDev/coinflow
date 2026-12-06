package com.revilla.labs.coinflow.core.data.di

import com.revilla.labs.coinflow.core.data.repository.RoomBudgetRepository
import com.revilla.labs.coinflow.core.data.repository.RoomExpenseRepository
import com.revilla.labs.coinflow.core.domain.repository.BudgetRepository
import com.revilla.labs.coinflow.core.domain.repository.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    fun bindExpenseRepository(repository: RoomExpenseRepository): ExpenseRepository

    @Binds
    fun bindBudgetRepository(repository: RoomBudgetRepository): BudgetRepository
}
