package com.revilla.labs.coinflow.feature.settings.impl.navigation

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object SettingsNavigationModule {

    @Provides
    @IntoSet
    fun provideSettingsEntryBuilder(): EntryBuilder = { navigator -> settingsEntries(navigator) }
}
