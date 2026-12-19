package com.core.architecture.presentation.di

import com.core.architecture.domain.data.FailureResult
import com.core.architecture.domain.mapper.Mapper
import com.core.architecture.presentation.data.DefaultFailureDataMapper
import com.core.architecture.presentation.model.FailureData
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityRetainedComponent

@Module
@InstallIn(ActivityRetainedComponent::class)
internal class PresentationArchitectureModule {

    @Provides
    fun providesDefaultFailureDataMapper(): Mapper<FailureResult, FailureData> {
        return DefaultFailureDataMapper()
    }
}
