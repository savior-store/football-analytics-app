package com.footballanalytics.di

import com.footballanalytics.data.repository.MatchRepository
import com.footballanalytics.data.repository.PredictionRepository
import com.footballanalytics.data.repository.PredictionRepositoryImpl
import com.footballanalytics.domain.repository.MatchRepository as DomainMatchRepository
import com.footballanalytics.domain.repository.PredictionRepository as DomainPredictionRepository
import com.google.dagger.hilt.InstallIn
import com.google.dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideMatchRepository(impl: MatchRepository): DomainMatchRepository = impl

    @Provides
    @Singleton
    fun providePredictionRepository(impl: PredictionRepositoryImpl): DomainPredictionRepository = impl
}