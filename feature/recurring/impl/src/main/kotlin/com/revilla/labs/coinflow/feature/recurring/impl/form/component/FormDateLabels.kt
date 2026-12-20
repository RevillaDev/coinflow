package com.revilla.labs.coinflow.feature.recurring.impl.form.component

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private val SpanishPeru: Locale = Locale.forLanguageTag("es-PE")

internal fun LocalDate.dayMonthAndYearLabel(): String =
    "$dayOfMonth ${month.getDisplayName(TextStyle.SHORT, SpanishPeru).trimEnd('.')} $year"
