package com.revilla.labs.coinflow.core.ui.presentation

import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.R
import org.junit.Assert.assertEquals
import org.junit.Test

class PaymentMethodPresentationTest {

    @Test
    fun `every payment method uses its own label`() {
        val expected = mapOf(
            PaymentMethod.CASH to R.string.payment_method_cash,
            PaymentMethod.CARD to R.string.payment_method_card,
            PaymentMethod.MOBILE_WALLET to R.string.payment_method_mobile_wallet,
        )

        expected.forEach { (paymentMethod, label) -> assertEquals(label, paymentMethod.labelRes) }
    }
}
