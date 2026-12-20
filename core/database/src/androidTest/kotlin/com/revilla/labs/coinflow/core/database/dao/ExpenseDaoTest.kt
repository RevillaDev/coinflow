package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.revilla.labs.coinflow.core.database.CoinflowDatabase
import com.revilla.labs.coinflow.core.database.entity.ExpenseEntity
import com.revilla.labs.coinflow.core.database.query.CategoryTotal
import com.revilla.labs.coinflow.core.database.query.MonthTotal
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseDaoTest {

    private lateinit var database: CoinflowDatabase
    private lateinit var expenseDao: ExpenseDao

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CoinflowDatabase::class.java,
        ).build()
        expenseDao = database.expenseDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedExpenseIsObservedWithEveryValue() = runTest {
        val id = expenseDao.insert(
            expense(
                amountMinorUnits = 1_250,
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                date = LocalDate.of(2026, 12, 3),
                note = "Taxi",
            ),
        )

        assertEquals(
            ExpenseEntity(
                id = id,
                amountMinorUnits = 1_250,
                category = Category.TRANSPORT,
                paymentMethod = PaymentMethod.MOBILE_WALLET,
                date = LocalDate.of(2026, 12, 3),
                note = "Taxi",
            ),
            expenseDao.observeById(id).first(),
        )
    }

    @Test
    fun updatedExpenseReplacesItsPreviousValues() = runTest {
        val id = expenseDao.insert(expense(amountMinorUnits = 1_000, note = "Lunch"))

        expenseDao.update(expense(id = id, amountMinorUnits = 1_800, note = "Dinner"))

        val stored = expenseDao.observeById(id).first()
        assertEquals(1_800L, stored?.amountMinorUnits)
        assertEquals("Dinner", stored?.note)
    }

    @Test
    fun deletedExpenseIsNoLongerObserved() = runTest {
        val keptId = expenseDao.insert(expense(note = "Kept"))
        val deletedId = expenseDao.insert(expense(note = "Deleted"))

        expenseDao.deleteById(deletedId)

        assertNull(expenseDao.observeById(deletedId).first())
        assertEquals(listOf(keptId), expenseDao.observeAll().first().map { expense -> expense.id })
    }

    @Test
    fun allExpensesAreNewestFirst() = runTest {
        expenseDao.insert(expense(date = LocalDate.of(2026, 11, 20), note = "Older"))
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 5), note = "Newer"))

        assertEquals(listOf("Newer", "Older"), expenseDao.observeAll().first().map { expense -> expense.note })
    }

    @Test
    fun expensesOnTheSameDayAreMostRecentlyAddedFirst() = runTest {
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 5), note = "Breakfast"))
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 5), note = "Lunch"))

        assertEquals(listOf("Lunch", "Breakfast"), expenseDao.observeAll().first().map { expense -> expense.note })
    }

    @Test
    fun expensesBetweenTwoDatesIncludeBothEndsNewestFirst() = runTest {
        expenseDao.insert(expense(date = LocalDate.of(2026, 11, 30), note = "Before"))
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 1), note = "First day"))
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 15), note = "Middle"))
        expenseDao.insert(expense(date = LocalDate.of(2026, 12, 31), note = "Last day"))
        expenseDao.insert(expense(date = LocalDate.of(2027, 1, 1), note = "After"))

        val december = expenseDao.observeBetween(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).first()

        assertEquals(listOf("Last day", "Middle", "First day"), december.map { expense -> expense.note })
    }

    @Test
    fun totalsByCategoryAddUpExpensesInTheRangeLargestFirst() = runTest {
        expenseDao.insert(expense(amountMinorUnits = 1_000, category = Category.FOOD, date = LocalDate.of(2026, 12, 2)))
        expenseDao.insert(expense(amountMinorUnits = 2_500, category = Category.FOOD, date = LocalDate.of(2026, 12, 9)))
        expenseDao.insert(expense(amountMinorUnits = 5_000, category = Category.UTILITIES, date = LocalDate.of(2026, 12, 4)))
        expenseDao.insert(expense(amountMinorUnits = 900, category = Category.TRANSPORT, date = LocalDate.of(2026, 12, 6)))
        expenseDao.insert(expense(amountMinorUnits = 9_999, category = Category.LEISURE, date = LocalDate.of(2026, 11, 28)))

        val totals = expenseDao.observeTotalsByCategory(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).first()

        assertEquals(
            listOf(
                CategoryTotal(Category.UTILITIES, 5_000),
                CategoryTotal(Category.FOOD, 3_500),
                CategoryTotal(Category.TRANSPORT, 900),
            ),
            totals,
        )
    }

    @Test
    fun monthlyTotalsAddUpExpensesPerMonthOldestFirst() = runTest {
        expenseDao.insert(expense(amountMinorUnits = 4_000, date = LocalDate.of(2026, 10, 31)))
        expenseDao.insert(expense(amountMinorUnits = 1_500, date = LocalDate.of(2026, 12, 1)))
        expenseDao.insert(expense(amountMinorUnits = 2_000, date = LocalDate.of(2026, 12, 31)))
        expenseDao.insert(expense(amountMinorUnits = 3_000, date = LocalDate.of(2026, 7, 15)))

        val totals = expenseDao.observeMonthlyTotals(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 12, 31)).first()

        assertEquals(
            listOf(
                MonthTotal(YearMonth.of(2026, 10), 4_000),
                MonthTotal(YearMonth.of(2026, 12), 3_500),
            ),
            totals,
        )
    }

    @Test
    fun anExpenseKeepsTheRecurringExpenseItCameFrom() = runTest {
        val id = expenseDao.insert(expense(recurringExpenseId = 7))

        assertEquals(7L, expenseDao.observeById(id).first()?.recurringExpenseId)
    }

    @Test
    fun clearingARecurringExpenseKeepsItsExpensesWithoutTheLink() = runTest {
        val generated = expenseDao.insert(expense(recurringExpenseId = 7))
        val other = expenseDao.insert(expense(recurringExpenseId = 8))

        expenseDao.clearRecurringExpense(7)

        assertNull(expenseDao.observeById(generated).first()?.recurringExpenseId)
        assertEquals(8L, expenseDao.observeById(other).first()?.recurringExpenseId)
    }

    private fun expense(
        id: Long = 0,
        amountMinorUnits: Long = 3_590,
        category: Category = Category.FOOD,
        paymentMethod: PaymentMethod = PaymentMethod.CASH,
        date: LocalDate = LocalDate.of(2026, 12, 5),
        note: String = "",
        recurringExpenseId: Long? = null,
    ) = ExpenseEntity(
        id = id,
        amountMinorUnits = amountMinorUnits,
        category = category,
        paymentMethod = paymentMethod,
        date = date,
        note = note,
        recurringExpenseId = recurringExpenseId,
    )
}
