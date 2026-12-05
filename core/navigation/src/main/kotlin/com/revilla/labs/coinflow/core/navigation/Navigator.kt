package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.NavKey

class Navigator(
    private val backStack: MutableList<NavKey>,
    private val startKey: NavKey,
) {

    fun navigate(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun navigateToTopLevel(key: NavKey) {
        backStack.clear()
        backStack.add(startKey)
        if (key != startKey) backStack.add(key)
    }

    fun goBack() {
        if (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
