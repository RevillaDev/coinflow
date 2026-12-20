package com.revilla.labs.coinflow.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.YearMonth

@Entity(tableName = "recurring_expenses")
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "amount_minor_units")
    val amountMinorUnits: Long,
    val category: Category,
    @ColumnInfo(name = "payment_method")
    val paymentMethod: PaymentMethod,
    @ColumnInfo(name = "day_of_month")
    val dayOfMonth: Int,
    @ColumnInfo(name = "start_month")
    val startMonth: YearMonth,
    @ColumnInfo(name = "last_registered_month")
    val lastRegisteredMonth: YearMonth?,
    @ColumnInfo(name = "is_paused")
    val isPaused: Boolean,
)
