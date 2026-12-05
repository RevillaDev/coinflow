package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

typealias EntryBuilder = EntryProviderScope<NavKey>.(Navigator) -> Unit
