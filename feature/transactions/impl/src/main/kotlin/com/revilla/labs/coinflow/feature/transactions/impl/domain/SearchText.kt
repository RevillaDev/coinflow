package com.revilla.labs.coinflow.feature.transactions.impl.domain

import java.text.Normalizer
import java.util.Locale

private val CombiningMarks = Regex("\\p{Mn}+")

internal fun String.normalizedForSearch(): String =
    Normalizer.normalize(trim(), Normalizer.Form.NFD)
        .replace(CombiningMarks, "")
        .lowercase(Locale.ROOT)
