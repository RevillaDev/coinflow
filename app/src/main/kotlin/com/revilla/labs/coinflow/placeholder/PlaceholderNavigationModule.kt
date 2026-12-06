package com.revilla.labs.coinflow.placeholder

import com.revilla.labs.coinflow.core.navigation.EntryBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object PlaceholderNavigationModule {

    @Provides
    @IntoSet
    fun providePlaceholderEntryBuilder(): EntryBuilder = { _ -> placeholderEntries() }
}
