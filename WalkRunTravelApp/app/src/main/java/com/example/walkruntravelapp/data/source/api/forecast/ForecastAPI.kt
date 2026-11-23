package com.example.walkruntravelapp.data.source.api.forecast

import com.example.walkruntravelapp.data.source.api.forecast.entities.ForecastModelRemote
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ForecastAPI{
    @POST("get-weather")
    suspend fun getForecast(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double
    ): Response<ForecastModelRemote>
}