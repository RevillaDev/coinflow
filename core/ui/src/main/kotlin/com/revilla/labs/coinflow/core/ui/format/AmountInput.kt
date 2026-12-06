package com.revilla.labs.coinflow.core.ui.format

import com.revilla.labs.coinflow.core.model.Money

object AmountInput {

    fun sanitize(input: String): String = ""

    fun toMoney(text: String): Money? = Money.ZERO
}
