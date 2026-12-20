package com.revilla.labs.coinflow.feature.recurring.impl.navigation

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object RecurringNavigationModule {

    @Provides
    @IntoSet
    fun provideRecurringEntryBuilder(): EntryBuilder = { navigator -> recurringEntries(navigator) }
}
