package com.revilla.labs.coinflow.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoinflowDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), CoinflowDatabase::class.java)

    @Test
    fun migratingFrom1To2KeepsExpensesWithoutARecurringLink() {
        helper.createDatabase(DATABASE_NAME, 1).use { database ->
            database.execSQL(
                "INSERT INTO expenses (id, amount_minor_units, category, payment_method, date, note) " +
                    "VALUES (1, 3590, 'food', 'cash', 20792, 'Menú del día')",
            )
        }

        val migrated = helper.runMigrationsAndValidate(DATABASE_NAME, 2, true)

        migrated.query("SELECT amount_minor_units, note, recurring_expense_id FROM expenses WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(3590L, cursor.getLong(0))
            assertEquals("Menú del día", cursor.getString(1))
            assertTrue(cursor.isNull(2))
        }
    }

    @Test
    fun migratingFrom1To2AddsAnEmptyRecurringExpensesTable() {
        helper.createDatabase(DATABASE_NAME, 1).close()

        val migrated = helper.runMigrationsAndValidate(DATABASE_NAME, 2, true)

        migrated.query("SELECT COUNT(*) FROM recurring_expenses").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(0, cursor.getInt(0))
        }
    }

    private companion object {
        const val DATABASE_NAME = "coinflow-migration-test.db"
    }
}
