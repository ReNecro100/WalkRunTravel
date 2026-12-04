package com.example.walkruntravelapp.data.source.api.yandex

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Header

@Serializable
data class YandexUserInfoDto(
    @SerialName("id") val id: String,
    @SerialName("first_name") val firstName: String? = null,
    @SerialName("last_name") val lastName: String? = null,
    @SerialName("default_email") val defaultEmail: String? = null,
    @SerialName("login") val login: String? = null
)

interface YandexIdAPI {
    @GET("info?format=json")
    suspend fun getUserInfo(
        @Header("Authorization") authHeader: String
    ): YandexUserInfoDto
}
