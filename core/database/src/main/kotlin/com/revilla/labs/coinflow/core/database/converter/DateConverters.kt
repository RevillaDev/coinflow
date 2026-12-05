package com.revilla.labs.coinflow.core.database.converter

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.YearMonth

class DateConverters {

    @TypeConverter
    fun fromLocalDate(date: LocalDate): Long = date.toEpochDay()

    @TypeConverter
    fun toLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    @TypeConverter
    fun fromYearMonth(month: YearMonth): String = month.toString()

    @TypeConverter
    fun toYearMonth(value: String): YearMonth = YearMonth.parse(value)
}
