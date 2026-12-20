package com.revilla.labs.coinflow.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["date"]), Index(value = ["recurring_expense_id"])],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "amount_minor_units")
    val amountMinorUnits: Long,
    val category: Category,
    @ColumnInfo(name = "payment_method")
    val paymentMethod: PaymentMethod,
    val date: LocalDate,
    val note: String,
    @ColumnInfo(name = "recurring_expense_id")
    val recurringExpenseId: Long? = null,
)
