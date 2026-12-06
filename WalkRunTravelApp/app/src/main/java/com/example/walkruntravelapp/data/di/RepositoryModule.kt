package com.example.walkruntravelapp.data.di

import com.example.walkruntravelapp.data.repoImpl.AIResponseRepoImpl
import com.example.walkruntravelapp.data.repoImpl.ForecastRepoImpl
import com.example.walkruntravelapp.data.repoImpl.RouteRepoImpl
import com.example.walkruntravelapp.data.repoImpl.SettingsRepoImpl
import com.example.walkruntravelapp.data.repoImpl.UserDataRepoImpl
import com.example.walkruntravelapp.data.source.api.yandex.YandexAuthManager
import com.example.walkruntravelapp.domain.repository.AIResponseRepo
import com.example.walkruntravelapp.domain.repository.ForecastRepo
import com.example.walkruntravelapp.domain.repository.LocationTrackerRepo
import com.example.walkruntravelapp.domain.repository.RouteRepo
import com.example.walkruntravelapp.domain.repository.SettingsRepo
import com.example.walkruntravelapp.domain.repository.UserDataRepo
import com.example.walkruntravelapp.domain.repository.YandexAuthBinder
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAIResponseRepository(
        impl: AIResponseRepoImpl
    ): AIResponseRepo

    @Binds
    @Singleton
    abstract fun bindForecastRepository(
        impl: ForecastRepoImpl
    ): ForecastRepo

    @Binds
    @Singleton
    abstract fun bindRouteRepository(
        impl: RouteRepoImpl
    ): RouteRepo

    @Binds
    @Singleton
    abstract fun bindLocationTrackerRepository(
        impl: RouteRepoImpl
    ): LocationTrackerRepo

    @Binds
    @Singleton
    abstract fun bindUserDataRepository(
        impl: UserDataRepoImpl
    ): UserDataRepo

    @Binds
    @Singleton
    abstract fun bindYandexAuthBinder(impl: YandexAuthManager): YandexAuthBinder

    @Binds
    @Singleton
    abstract fun bindSettingsRepo(impl: SettingsRepoImpl): SettingsRepo

}