package com.core.datetimeutils.di

import com.core.datetimeutils.DateTimeProvider
import com.core.datetimeutils.DateTimeProviderImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent
import dagger.hilt.android.scopes.ActivityRetainedScoped

@Module
@InstallIn(ActivityRetainedComponent::class)
internal object DateTimeUtilsModule {

    @Provides
    @ActivityRetainedScoped
    fun providesDateTimeProvider(): DateTimeProvider = DateTimeProviderImpl()
}
