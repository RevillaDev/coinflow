package com.revilla.labs.coinflow.core.model

enum class Category(val id: String) {
    FOOD("food"),
    TRANSPORT("transport"),
    UTILITIES("utilities"),
    SHOPPING("shopping"),
    HEALTH("health"),
    LEISURE("leisure");

    companion object {
        fun fromId(id: String): Category? = entries.firstOrNull { category -> category.id == id }
    }
}
