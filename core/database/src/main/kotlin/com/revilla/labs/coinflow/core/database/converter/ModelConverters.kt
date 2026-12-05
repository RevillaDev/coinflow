package com.revilla.labs.coinflow.core.database.converter

import androidx.room.TypeConverter
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod

class ModelConverters {

    @TypeConverter
    fun fromCategory(category: Category): String = category.id

    @TypeConverter
    fun toCategory(id: String): Category =
        checkNotNull(Category.fromId(id)) { "Unknown category id: $id" }

    @TypeConverter
    fun fromPaymentMethod(paymentMethod: PaymentMethod): String = paymentMethod.id

    @TypeConverter
    fun toPaymentMethod(id: String): PaymentMethod =
        checkNotNull(PaymentMethod.fromId(id)) { "Unknown payment method id: $id" }

    @TypeConverter
    fun fromBudgetScope(scope: BudgetScope): String = when (scope) {
        BudgetScope.Overall -> OVERALL_SCOPE
        is BudgetScope.ForCategory -> fromCategory(scope.category)
    }

    @TypeConverter
    fun toBudgetScope(value: String): BudgetScope =
        if (value == OVERALL_SCOPE) BudgetScope.Overall else BudgetScope.ForCategory(toCategory(value))

    private companion object {
        const val OVERALL_SCOPE = "overall"
    }
}
