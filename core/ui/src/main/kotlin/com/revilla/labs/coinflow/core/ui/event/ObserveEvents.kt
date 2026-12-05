package com.revilla.labs.coinflow.core.ui.event

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow

@Composable
fun <T> ObserveEvents(events: Flow<T>, onEvent: (T) -> Unit) {
}
