package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Insert
    suspend fun insert(expense: ExpenseEntity): Long

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE expenses SET recurring_expense_id = recurring_expense_id WHERE recurring_expense_id = :recurringExpenseId")
    suspend fun clearRecurringExpense(recurringExpenseId: Long)

    @Query("SELECT * FROM expenses WHERE id = :id")
    fun observeById(id: Long): Flow<ExpenseEntity?>

    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE date BETWEEN :start AND :end ORDER BY date DESC, id DESC")
    fun observeBetween(start: LocalDate, end: LocalDate): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT category, SUM(amount_minor_units) AS totalMinorUnits
        FROM expenses
        WHERE date BETWEEN :start AND :end
        GROUP BY category
        ORDER BY totalMinorUnits DESC
        """,
    )
    fun observeTotalsByCategory(start: LocalDate, end: LocalDate): Flow<List<CategoryTotal>>

    @Query(
        """
        SELECT strftime('%Y-%m', date * 86400, 'unixepoch') AS month,
               SUM(amount_minor_units) AS totalMinorUnits
        FROM expenses
        WHERE date BETWEEN :start AND :end
        GROUP BY month
        ORDER BY month ASC
        """,
    )
    fun observeMonthlyTotals(start: LocalDate, end: LocalDate): Flow<List<MonthTotal>>
}
