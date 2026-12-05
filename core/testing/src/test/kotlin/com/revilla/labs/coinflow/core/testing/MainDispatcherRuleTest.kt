package com.revilla.labs.coinflow.core.testing

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainDispatcherRuleTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `coroutines launched on the main dispatcher run right away on the test dispatcher`() {
        var hasRun = false

        CoroutineScope(Dispatchers.Main).launch { hasRun = true }

        assertTrue(hasRun)
    }
}
