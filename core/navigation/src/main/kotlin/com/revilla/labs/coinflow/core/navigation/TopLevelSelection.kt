package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.NavKey

fun List<NavKey>.currentTopLevelKey(topLevelKeys: Set<NavKey>): NavKey? =
    lastOrNull { key -> key in topLevelKeys }
