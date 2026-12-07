package com.revilla.labs.coinflow.feature.transactions.impl.navigation

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object TransactionsNavigationModule {

    @Provides
    @IntoSet
    fun provideTransactionsEntryBuilder(): EntryBuilder = { navigator -> transactionsEntries(navigator) }
}
