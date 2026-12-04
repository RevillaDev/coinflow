package com.revilla.labs.coinflow.core.model

enum class Category(val id: String) {
    FOOD(""),
    TRANSPORT(""),
    UTILITIES(""),
    SHOPPING(""),
    HEALTH(""),
    LEISURE("");

    companion object {
        fun fromId(id: String): Category? = null
    }
}
