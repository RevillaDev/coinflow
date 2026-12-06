package com.revilla.labs.coinflow

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.revilla.labs.coinflow.core.navigation.EntryBuilder

@Composable
fun CoinflowApp(entryBuilders: Set<EntryBuilder>, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize())
}
