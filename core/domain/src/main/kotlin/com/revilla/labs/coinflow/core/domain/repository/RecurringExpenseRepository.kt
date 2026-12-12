package com.revilla.labs.coinflow.core.domain.repository

import com.revilla.labs.coinflow.core.model.RecurringExpense
import kotlinx.coroutines.flow.Flow

interface RecurringExpenseRepository {

    fun observeRecurringExpenses(): Flow<List<RecurringExpense>>

    fun observeRecurringExpense(id: Long): Flow<RecurringExpense?>

    suspend fun addRecurringExpense(recurringExpense: RecurringExpense): Long

    suspend fun updateRecurringExpense(recurringExpense: RecurringExpense)

    suspend fun deleteRecurringExpense(id: Long)
}
