package com.revilla.labs.coinflow.feature.home.impl.home.component

import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val SpanishPeru: Locale = Locale.forLanguageTag("es-PE")
private val MonthAndYearFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", SpanishPeru)

internal fun YearMonth.displayName(): String = MonthAndYearFormatter.format(this).capitalized()

internal fun Month.shortName(): String =
    getDisplayName(TextStyle.SHORT_STANDALONE, SpanishPeru).trimEnd('.').capitalized()

private fun String.capitalized(): String = replaceFirstChar { char -> char.titlecase(SpanishPeru) }
