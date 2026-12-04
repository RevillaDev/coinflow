package com.revilla.labs.coinflow.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentMethodTest {

    @Test
    fun `payment method ids are stable because they are persisted`() {
        val ids = PaymentMethod.entries.map { paymentMethod -> paymentMethod.id }

        assertEquals(listOf("cash", "card", "mobile_wallet"), ids)
    }

    @Test
    fun `every payment method is found by its id`() {
        PaymentMethod.entries.forEach { paymentMethod ->
            assertEquals(paymentMethod, PaymentMethod.fromId(paymentMethod.id))
        }
    }

    @Test
    fun `an unknown id has no payment method`() {
        assertNull(PaymentMethod.fromId("crypto"))
    }
}
