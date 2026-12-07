package com.revilla.labs.coinflow.feature.budgets.impl.budgets.component

import com.revilla.labs.coinflow.core.model.BudgetProgress
import com.revilla.labs.coinflow.core.model.Money
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val SpanishPeru: Locale = Locale.forLanguageTag("es-PE")
private val MonthFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL", SpanishPeru)
private const val WHOLE_PERCENTAGE = 100

internal fun YearMonth.monthName(): String =
    MonthFormatter.format(this).replaceFirstChar { char -> char.titlecase(SpanishPeru) }

internal val BudgetProgress.share: Float
    get() = if (budget.limit <= Money.ZERO) 0f else spent.minorUnits.toFloat() / budget.limit.minorUnits

internal val BudgetProgress.usedPercentage: Int
    get() = (share * WHOLE_PERCENTAGE).roundToInt()

internal val BudgetProgress.remaining: Money
    get() = budget.limit - spent
