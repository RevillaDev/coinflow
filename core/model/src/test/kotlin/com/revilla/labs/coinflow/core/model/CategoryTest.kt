package com.revilla.labs.coinflow.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryTest {

    @Test
    fun `category ids are stable because they are persisted`() {
        val ids = Category.entries.map { category -> category.id }

        assertEquals(listOf("food", "transport", "utilities", "shopping", "health", "leisure"), ids)
    }

    @Test
    fun `every category is found by its id`() {
        Category.entries.forEach { category ->
            assertEquals(category, Category.fromId(category.id))
        }
    }

    @Test
    fun `an unknown id has no category`() {
        assertNull(Category.fromId("travel"))
    }
}
