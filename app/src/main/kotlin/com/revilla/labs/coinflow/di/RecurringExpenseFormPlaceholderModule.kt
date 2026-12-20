package com.revilla.labs.coinflow.di

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import com.revilla.labs.coinflow.feature.recurring.api.AddRecurringExpenseKey
import com.revilla.labs.coinflow.feature.recurring.api.EditRecurringExpenseKey
import com.revilla.labs.coinflow.navigation.RecurringExpenseFormPlaceholder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object RecurringExpenseFormPlaceholderModule {

    @Provides
    @IntoSet
    fun provideRecurringExpenseFormPlaceholder(): EntryBuilder = { _ ->
        entry<AddRecurringExpenseKey> { RecurringExpenseFormPlaceholder() }
        entry<EditRecurringExpenseKey> { RecurringExpenseFormPlaceholder() }
    }
}
