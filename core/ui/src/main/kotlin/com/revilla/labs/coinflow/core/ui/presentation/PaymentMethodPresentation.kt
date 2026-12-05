package com.revilla.labs.coinflow.core.ui.presentation

import androidx.annotation.StringRes
import com.revilla.labs.coinflow.core.model.PaymentMethod
import com.revilla.labs.coinflow.core.ui.R

@get:StringRes
val PaymentMethod.labelRes: Int
    get() = when (this) {
        PaymentMethod.CASH -> R.string.payment_method_cash
        PaymentMethod.CARD -> R.string.payment_method_card
        PaymentMethod.MOBILE_WALLET -> R.string.payment_method_mobile_wallet
    }
