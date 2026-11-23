package com.example.walkruntravelapp.data.di.api

import com.example.walkruntravelapp.data.source.api.forecast.ForecastAPI
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object WeatherAPIModel {

    @Provides
    @Singleton
    fun provideWeatherApiService(retrofit: Retrofit): ForecastAPI =
        retrofit.create(ForecastAPI::class.java)
}
