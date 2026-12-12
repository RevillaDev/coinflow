package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.revilla.labs.coinflow.core.database.CoinflowDatabase
import com.revilla.labs.coinflow.core.database.entity.RecurringExpenseEntity
import com.revilla.labs.coinflow.core.model.Category
import com.revilla.labs.coinflow.core.model.PaymentMethod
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
class RecurringExpenseDaoTest {

    private lateinit var database: CoinflowDatabase
    private lateinit var recurringExpenseDao: RecurringExpenseDao

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CoinflowDatabase::class.java,
        ).build()
        recurringExpenseDao = database.recurringExpenseDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertedRecurringExpenseIsObservedWithEveryValue() = runTest {
        val id = recurringExpenseDao.insert(
            recurringExpense(name = "Internet hogar", lastRegisteredMonth = YearMonth.of(2026, 11)),
        )

        assertEquals(
            recurringExpense(id = id, name = "Internet hogar", lastRegisteredMonth = YearMonth.of(2026, 11)),
            recurringExpenseDao.observeById(id).first(),
        )
    }

    @Test
    fun aRecurringExpenseNeverRegisteredHasNoLastMonth() = runTest {
        val id = recurringExpenseDao.insert(recurringExpense(lastRegisteredMonth = null))

        assertNull(recurringExpenseDao.observeById(id).first()?.lastRegisteredMonth)
    }

    @Test
    fun allRecurringExpensesAreOrderedByDayOfMonth() = runTest {
        recurringExpenseDao.insert(recurringExpense(name = "Plan de celular", dayOfMonth = 20))
        recurringExpenseDao.insert(recurringExpense(name = "Alquiler", dayOfMonth = 1))
        recurringExpenseDao.insert(recurringExpense(name = "Streaming", dayOfMonth = 10))

        assertEquals(
            listOf("Alquiler", "Streaming", "Plan de celular"),
            recurringExpenseDao.observeAll().first().map { recurring -> recurring.name },
        )
    }

    @Test
    fun anUpdatedRecurringExpenseKeepsItsNewValues() = runTest {
        val id = recurringExpenseDao.insert(recurringExpense(isPaused = false))

        recurringExpenseDao.update(recurringExpense(id = id, isPaused = true))

        assertEquals(true, recurringExpenseDao.observeById(id).first()?.isPaused)
    }

    @Test
    fun aDeletedRecurringExpenseIsGone() = runTest {
        val id = recurringExpenseDao.insert(recurringExpense())
        assertEquals(1, recurringExpenseDao.observeAll().first().size)

        recurringExpenseDao.deleteById(id)

        assertNull(recurringExpenseDao.observeById(id).first())
    }

    private fun recurringExpense(
        id: Long = 0,
        name: String = "Streaming",
        dayOfMonth: Int = 10,
        lastRegisteredMonth: YearMonth? = null,
        isPaused: Boolean = false,
    ) = RecurringExpenseEntity(
        id = id,
        name = name,
        amountMinorUnits = 4_490,
        category = Category.LEISURE,
        paymentMethod = PaymentMethod.CARD,
        dayOfMonth = dayOfMonth,
        startMonth = YearMonth.of(2026, 12),
        lastRegisteredMonth = lastRegisteredMonth,
        isPaused = isPaused,
    )
}
