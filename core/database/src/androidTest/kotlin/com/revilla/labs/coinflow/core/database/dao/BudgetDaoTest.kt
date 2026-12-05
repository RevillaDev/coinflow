package com.revilla.labs.coinflow.core.database.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.revilla.labs.coinflow.core.database.CoinflowDatabase
import com.revilla.labs.coinflow.core.database.entity.BudgetEntity
import com.revilla.labs.coinflow.core.model.BudgetScope
import com.revilla.labs.coinflow.core.model.Category
import java.time.YearMonth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetDaoTest {

    private lateinit var database: CoinflowDatabase
    private lateinit var budgetDao: BudgetDao

    private val december = YearMonth.of(2026, 12)

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CoinflowDatabase::class.java,
        ).build()
        budgetDao = database.budgetDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun budgetsForAMonthIncludeOnlyThatMonth() = runTest {
        budgetDao.save(budget(month = YearMonth.of(2026, 11), limitMinorUnits = 100_000))
        budgetDao.save(budget(month = december, limitMinorUnits = 150_000))

        val budgets = budgetDao.observeForMonth(december).first()

        assertEquals(listOf(150_000L), budgets.map { budget -> budget.limitMinorUnits })
    }

    @Test
    fun overallAndCategoryBudgetsShareAMonth() = runTest {
        budgetDao.save(budget(scope = BudgetScope.Overall))
        budgetDao.save(budget(scope = BudgetScope.ForCategory(Category.FOOD)))
        budgetDao.save(budget(scope = BudgetScope.ForCategory(Category.LEISURE)))

        val scopes = budgetDao.observeForMonth(december).first().map { budget -> budget.scope }.toSet()

        assertEquals(
            setOf(
                BudgetScope.Overall,
                BudgetScope.ForCategory(Category.FOOD),
                BudgetScope.ForCategory(Category.LEISURE),
            ),
            scopes,
        )
    }

    @Test
    fun savingABudgetForTheSameMonthAndScopeReplacesIt() = runTest {
        budgetDao.save(budget(scope = BudgetScope.ForCategory(Category.FOOD), limitMinorUnits = 40_000))

        budgetDao.save(budget(scope = BudgetScope.ForCategory(Category.FOOD), limitMinorUnits = 55_000))

        assertEquals(listOf(55_000L), budgetDao.observeForMonth(december).first().map { budget -> budget.limitMinorUnits })
    }

    @Test
    fun deletedBudgetIsNoLongerObserved() = runTest {
        val keptId = budgetDao.save(budget(scope = BudgetScope.Overall))
        val deletedId = budgetDao.save(budget(scope = BudgetScope.ForCategory(Category.SHOPPING)))

        budgetDao.deleteById(deletedId)

        assertEquals(listOf(keptId), budgetDao.observeForMonth(december).first().map { budget -> budget.id })
    }

    private fun budget(
        month: YearMonth = december,
        scope: BudgetScope = BudgetScope.Overall,
        limitMinorUnits: Long = 150_000,
    ) = BudgetEntity(
        month = month,
        scope = scope,
        limitMinorUnits = limitMinorUnits,
    )
}
