package com.revilla.labs.coinflow.feature.home.impl.navigation

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object HomeNavigationModule {

    @Provides
    @IntoSet
    fun provideHomeEntryBuilder(): EntryBuilder = { navigator -> homeEntries(navigator) }
}
