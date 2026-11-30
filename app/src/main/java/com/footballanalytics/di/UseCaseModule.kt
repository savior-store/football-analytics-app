package com.footballanalytics.di

import com.footballanalytics.domain.usecase.GetCompetitionsUseCase
import com.footballanalytics.domain.usecase.GetHeadToHeadUseCase
import com.footballanalytics.domain.usecase.GetMatchesUseCase
import com.footballanalytics.domain.usecase.GetStandingsUseCase
import com.footballanalytics.domain.usecase.GetTeamDetailsUseCase
import com.footballanalytics.domain.usecase.GetTeamFormUseCase
import com.footballanalytics.domain.usecase.GetTeamMatchesUseCase
import com.footballanalytics.domain.usecase.PredictMatchUseCase
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetCompetitionsUseCase(useCase: GetCompetitionsUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetMatchesUseCase(useCase: GetMatchesUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetTeamMatchesUseCase(useCase: GetTeamMatchesUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetStandingsUseCase(useCase: GetStandingsUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetTeamDetailsUseCase(useCase: GetTeamDetailsUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetHeadToHeadUseCase(useCase: GetHeadToHeadUseCase) = useCase

    @Provides
    @Singleton
    fun provideGetTeamFormUseCase(useCase: GetTeamFormUseCase) = useCase

    @Provides
    @Singleton
    fun providePredictMatchUseCase(useCase: PredictMatchUseCase) = useCase
}