package com.revilla.labs.coinflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.revilla.labs.coinflow.core.designsystem.theme.CoinflowTheme
import com.revilla.labs.coinflow.core.domain.usecase.RegisterDueRecurringExpensesUseCase
import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var entryBuilders: Set<@JvmSuppressWildcards EntryBuilder>

    @Inject
    lateinit var registerDueRecurringExpenses: RegisterDueRecurringExpensesUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) { registerDueRecurringExpenses() }
        }
        setContent {
            CoinflowTheme {
                CoinflowApp(entryBuilders = entryBuilders)
            }
        }
    }
}
