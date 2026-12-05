package com.revilla.labs.coinflow.core.database.converter

import androidx.room.TypeConverter
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod

class ModelConverters {

    @TypeConverter
    fun fromCategory(category: Category): String = ""

    @TypeConverter
    fun toCategory(id: String): Category = Category.FOOD

    @TypeConverter
    fun fromPaymentMethod(paymentMethod: PaymentMethod): String = ""

    @TypeConverter
    fun toPaymentMethod(id: String): PaymentMethod = PaymentMethod.CASH

    @TypeConverter
    fun fromBudgetScope(scope: BudgetScope): String = ""

    @TypeConverter
    fun toBudgetScope(value: String): BudgetScope = BudgetScope.Overall
}
