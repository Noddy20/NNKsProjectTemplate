package com.core.networkclient.clientfactory.di

import com.core.networkclient.BuildConfig
import com.core.networkclient.clientfactory.NetworkClientFactory
import com.core.networkclient.clientfactory.NetworkClientFactoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun providesNetworkClientFactory(): NetworkClientFactory = NetworkClientFactoryImpl(
        baseUrl = BuildConfig.BASE_URL
    )
}
