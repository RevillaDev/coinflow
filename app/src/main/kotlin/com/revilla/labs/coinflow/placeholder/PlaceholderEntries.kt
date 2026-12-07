package com.revilla.labs.coinflow.placeholder

import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.revilla.labs.coinflow.R
import com.revilla.labs.coinflow.feature.statistics.api.StatisticsKey

fun EntryProviderScope<NavKey>.placeholderEntries() {
    entry<StatisticsKey> { PlaceholderScreen(title = stringResource(R.string.destination_statistics)) }
}
