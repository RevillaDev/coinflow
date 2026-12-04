package com.revilla.labs.coinflow.core.model

enum class PaymentMethod(val id: String) {
    CASH("cash"),
    CARD("card"),
    MOBILE_WALLET("mobile_wallet");

    companion object {
        fun fromId(id: String): PaymentMethod? = entries.firstOrNull { paymentMethod -> paymentMethod.id == id }
    }
}
