package com.revilla.labs.coinflow.feature.transactions.impl.transactions.component

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val SpanishPeru: Locale = Locale.forLanguageTag("es-PE")

internal fun LocalDate.shortDayLabel(): String {
    val dayOfWeekName = dayOfWeek.getDisplayName(TextStyle.SHORT, SpanishPeru).trimEnd('.')
    val monthName = month.getDisplayName(TextStyle.SHORT, SpanishPeru).trimEnd('.')
    return "$dayOfWeekName $dayOfMonth $monthName"
}

internal fun String.capitalized(): String = replaceFirstChar { char -> char.titlecase(SpanishPeru) }
