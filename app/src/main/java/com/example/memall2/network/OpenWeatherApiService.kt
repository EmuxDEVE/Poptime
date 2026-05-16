package com.example.memall2.network

import model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query
//recupera condizione meteo da coordinate
interface OpenWeatherApiService {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric" //la temperatura in Celsius
    ): WeatherResponse
}