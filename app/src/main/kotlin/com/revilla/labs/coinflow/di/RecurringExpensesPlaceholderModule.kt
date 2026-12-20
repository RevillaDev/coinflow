package com.revilla.labs.coinflow.di

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import com.revilla.labs.coinflow.feature.recurring.api.RecurringExpensesKey
import com.revilla.labs.coinflow.navigation.RecurringExpensesPlaceholder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object RecurringExpensesPlaceholderModule {

    @Provides
    @IntoSet
    fun provideRecurringExpensesPlaceholder(): EntryBuilder = { _ -> entry<RecurringExpensesKey> { RecurringExpensesPlaceholder() } }
}
