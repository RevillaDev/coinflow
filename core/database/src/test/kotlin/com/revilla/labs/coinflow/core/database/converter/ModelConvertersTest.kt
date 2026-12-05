package com.revilla.labs.coinflow.core.database.converter

import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ModelConvertersTest {

    private val converters = ModelConverters()

    @Test
    fun `every category is stored by its persisted id`() {
        Category.entries.forEach { category ->
            assertEquals(category.id, converters.fromCategory(category))
        }
    }

    @Test
    fun `every category id is read back as its category`() {
        Category.entries.forEach { category ->
            assertEquals(category, converters.toCategory(category.id))
        }
    }

    @Test
    fun `an unknown category id is rejected`() {
        assertThrows(IllegalStateException::class.java) {
            converters.toCategory("groceries")
        }
    }

    @Test
    fun `every payment method is stored by its persisted id`() {
        PaymentMethod.entries.forEach { paymentMethod ->
            assertEquals(paymentMethod.id, converters.fromPaymentMethod(paymentMethod))
        }
    }

    @Test
    fun `every payment method id is read back as its payment method`() {
        PaymentMethod.entries.forEach { paymentMethod ->
            assertEquals(paymentMethod, converters.toPaymentMethod(paymentMethod.id))
        }
    }

    @Test
    fun `an unknown payment method id is rejected`() {
        assertThrows(IllegalStateException::class.java) {
            converters.toPaymentMethod("cheque")
        }
    }

    @Test
    fun `the overall budget scope is stored as overall`() {
        assertEquals("overall", converters.fromBudgetScope(BudgetScope.Overall))
    }

    @Test
    fun `a category budget scope is stored as its category id`() {
        assertEquals("leisure", converters.fromBudgetScope(BudgetScope.ForCategory(Category.LEISURE)))
    }

    @Test
    fun `every stored budget scope is read back as its scope`() {
        val scopes = listOf(BudgetScope.Overall) + Category.entries.map { category -> BudgetScope.ForCategory(category) }

        scopes.forEach { scope ->
            assertEquals(scope, converters.toBudgetScope(converters.fromBudgetScope(scope)))
        }
    }
}
