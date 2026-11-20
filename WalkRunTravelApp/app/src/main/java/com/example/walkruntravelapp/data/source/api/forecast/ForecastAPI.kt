package com.example.walkruntravelapp.data.source.api.forecast

import com.example.walkruntravelapp.data.source.api.forecast.entities.ForecastModelRemote
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ForecastAPI{
    @GET("get-weather")
    suspend fun getForecast(
        @Query("city") city: String
    ): Response<ForecastModelRemote>
}