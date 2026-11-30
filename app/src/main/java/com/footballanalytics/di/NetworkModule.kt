package com.footballanalytics.di

import com.footballanalytics.BuildConfig
import com.footballanalytics.data.api.FootballDataApiService
import com.footballanalytics.data.api.TheSportsDbApiService
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: android.content.Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val original = chain.request()
                val builder = original.newBuilder()
                    .header("Accept", "application/json")
                    .method(original.method, original.body)
                chain.proceed(builder.build())
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideFootballDataApi(okHttpClient: OkHttpClient, moshi: Moshi): FootballDataApiService {
        return Retrofit.Builder()
            .baseUrl(FootballDataApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(FootballDataApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideTheSportsDbApi(okHttpClient: OkHttpClient, moshi: Moshi): TheSportsDbApiService {
        return Retrofit.Builder()
            .baseUrl(TheSportsDbApiService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TheSportsDbApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAuthToken(): String {
        return BuildConfig.FOOTBALL_DATA_API_KEY.takeIf { it.isNotBlank() } ?: "YOUR_API_KEY_HERE"
    }
}