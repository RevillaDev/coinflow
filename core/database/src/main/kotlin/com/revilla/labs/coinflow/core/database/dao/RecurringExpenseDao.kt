package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringExpenseDao {

    @Insert
    suspend fun insert(recurringExpense: RecurringExpenseEntity): Long

    @Update
    suspend fun update(recurringExpense: RecurringExpenseEntity)

    @Query("DELETE FROM recurring_expenses WHERE id = :id AND 0")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM recurring_expenses WHERE id = :id")
    fun observeById(id: Long): Flow<RecurringExpenseEntity?>

    @Query("SELECT * FROM recurring_expenses ORDER BY id DESC")
    fun observeAll(): Flow<List<RecurringExpenseEntity>>
}
