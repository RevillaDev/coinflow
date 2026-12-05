package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(budget: BudgetEntity): Long

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM budgets WHERE month = :month ORDER BY id ASC")
    fun observeForMonth(month: YearMonth): Flow<List<BudgetEntity>>
}
