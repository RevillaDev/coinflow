package com.revilla.labs.coinflow.feature.transactions.impl.domain

import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.Money
import com.revilla.labs.coinflow.core.testing.data.anExpense
import com.revilla.labs.coinflow.core.testing.repository.FakeExpenseRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveTransactionsUseCaseTest {

    private val expenseRepository = FakeExpenseRepository()
    private val observeTransactions = ObserveTransactionsUseCase(expenseRepository)

    private val friday = LocalDate.of(2026, 12, 4)
    private val saturday = LocalDate.of(2026, 12, 5)

    @Test
    fun `expenses are grouped by day, newest day first and newest expense first`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Bus", date = friday))
        expenseRepository.addExpense(anExpense(note = "Mercado", date = saturday))
        expenseRepository.addExpense(anExpense(note = "Taxi", date = saturday))

        val history = observeTransactions(query = "", category = null).first()

        assertEquals(listOf(saturday, friday), history.days.map { day -> day.date })
        assertEquals(
            listOf(listOf("Taxi", "Mercado"), listOf("Bus")),
            history.days.map { day -> day.expenses.map { expense -> expense.note } },
        )
    }

    @Test
    fun `each day carries the total of its expenses`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 2_100, date = saturday))
        expenseRepository.addExpense(anExpense(amount = 1_500, date = saturday))
        expenseRepository.addExpense(anExpense(amount = 350, date = friday))

        val history = observeTransactions(query = "", category = null).first()

        assertEquals(listOf(Money(3_600), Money(350)), history.days.map { day -> day.total })
    }

    @Test
    fun `the history counts and adds up every expense it shows`() = runTest {
        expenseRepository.addExpense(anExpense(amount = 2_100, date = saturday))
        expenseRepository.addExpense(anExpense(amount = 350, date = friday))

        val history = observeTransactions(query = "", category = null).first()

        assertEquals(2, history.count)
        assertEquals(Money(2_450), history.total)
    }

    @Test
    fun `a category keeps only its expenses and drops days left empty`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Menú", category = Category.FOOD, date = saturday))
        expenseRepository.addExpense(anExpense(note = "Taxi", category = Category.TRANSPORT, date = saturday))
        expenseRepository.addExpense(anExpense(note = "Bus", category = Category.TRANSPORT, date = friday))

        val history = observeTransactions(query = "", category = Category.FOOD).first()

        assertEquals(
            listOf(listOf("Menú")),
            history.days.map { day -> day.expenses.map { expense -> expense.note } },
        )
    }

    @Test
    fun `the search matches the note ignoring case and accents`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Menú del día", date = saturday))
        expenseRepository.addExpense(anExpense(note = "Taxi", date = saturday))

        val history = observeTransactions(query = "MENU", category = null).first()

        assertEquals(listOf("Menú del día"), history.days.flatMap { day -> day.expenses.map { expense -> expense.note } })
    }

    @Test
    fun `a blank search shows every expense`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Menú", date = saturday))
        expenseRepository.addExpense(anExpense(note = "Taxi", date = friday))

        val history = observeTransactions(query = "   ", category = null).first()

        assertEquals(2, history.count)
    }

    @Test
    fun `the search and the category apply together`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Taxi al trabajo", category = Category.TRANSPORT, date = saturday))
        expenseRepository.addExpense(anExpense(note = "Taxi de regreso", category = Category.LEISURE, date = saturday))
        expenseRepository.addExpense(anExpense(note = "Bus", category = Category.TRANSPORT, date = friday))

        val history = observeTransactions(query = "taxi", category = Category.TRANSPORT).first()

        assertEquals(listOf("Taxi al trabajo"), history.days.flatMap { day -> day.expenses.map { expense -> expense.note } })
    }

    @Test
    fun `nothing matching gives an empty history`() = runTest {
        expenseRepository.addExpense(anExpense(note = "Taxi", date = saturday))

        val history = observeTransactions(query = "cine", category = null).first()

        assertEquals(TransactionHistory(days = emptyList(), count = 0, total = Money.ZERO), history)
    }
}
