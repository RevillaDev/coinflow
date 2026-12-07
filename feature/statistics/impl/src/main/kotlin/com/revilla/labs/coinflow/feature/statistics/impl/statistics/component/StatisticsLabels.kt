package com.revilla.labs.coinflow.feature.statistics.impl.statistics.component

import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.ui.format.AmountFormatter
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val SpanishPeru: Locale = Locale.forLanguageTag("es-PE")
private const val DECIMAL_POINT = '.'

internal fun YearMonth.shortName(): String =
    month.getDisplayName(TextStyle.SHORT_STANDALONE, SpanishPeru)
        .trimEnd('.')
        .replaceFirstChar { char -> char.titlecase(SpanishPeru) }

internal fun YearMonth.fullName(): String = month.getDisplayName(TextStyle.FULL_STANDALONE, SpanishPeru).lowercase(SpanishPeru)

internal fun Money.wholeSoles(): String = AmountFormatter.formatDigits(this).substringBefore(DECIMAL_POINT)
