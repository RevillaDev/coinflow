package com.revilla.labs.coinflow.core.navigation

import androidx.navigation3.runtime.NavKey

class Navigator(
    private val backStack: MutableList<NavKey>,
    private val startKey: NavKey,
) {

    fun navigate(key: NavKey) {
    }

    fun navigateToTopLevel(key: NavKey) {
    }

    fun goBack() {
    }
}
