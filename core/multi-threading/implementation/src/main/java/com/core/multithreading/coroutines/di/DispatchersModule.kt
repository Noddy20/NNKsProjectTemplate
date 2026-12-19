package com.core.multithreading.coroutines.di

import com.core.multithreading.coroutines.DispatchersProvider
import com.core.multithreading.coroutines.DispatchersProviderImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DispatchersModule {

    @Provides
    @Singleton
    fun providesDispatchersProvider(): DispatchersProvider = DispatchersProviderImpl()
}
