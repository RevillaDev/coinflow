package com.revilla.labs.coinflow.core.model

@JvmInline
value class Money(val minorUnits: Long) : Comparable<Money> {

    operator fun plus(other: Money): Money = this

    operator fun minus(other: Money): Money = this

    override fun compareTo(other: Money): Int = 0

    companion object {
        val ZERO = Money(0)
    }
}

fun Iterable<Money>.sum(): Money = Money.ZERO
