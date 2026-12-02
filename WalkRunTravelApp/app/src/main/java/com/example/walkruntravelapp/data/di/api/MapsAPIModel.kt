package com.example.walkruntravelapp.data.di.api

import com.yandex.mapkit.directions.DirectionsFactory
import com.yandex.mapkit.directions.driving.DrivingRouter
import com.yandex.mapkit.directions.driving.DrivingRouterType
import com.yandex.mapkit.search.SearchFactory
import com.yandex.mapkit.search.SearchManager
import com.yandex.mapkit.search.SearchManagerType
import com.yandex.mapkit.transport.TransportFactory
import com.yandex.mapkit.transport.masstransit.PedestrianRouter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MapsAPIModel {

    @Provides
    @Singleton
    fun providePedestrianRouter(): PedestrianRouter {
        return TransportFactory.getInstance().createPedestrianRouter()
    }

    @Provides
    @Singleton
    fun provideDrivingRouter(): DrivingRouter {
        return DirectionsFactory.getInstance().createDrivingRouter(DrivingRouterType.ONLINE)
    }

    @Provides
    @Singleton
    fun provideSearchManager(): SearchManager {
        return SearchFactory.getInstance().createSearchManager(SearchManagerType.ONLINE)
    }
}
