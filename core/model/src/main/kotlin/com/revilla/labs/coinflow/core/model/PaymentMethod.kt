package com.revilla.labs.coinflow.core.model

enum class PaymentMethod(val id: String) {
    CASH(""),
    CARD(""),
    MOBILE_WALLET("");

    companion object {
        fun fromId(id: String): PaymentMethod? = null
    }
}
