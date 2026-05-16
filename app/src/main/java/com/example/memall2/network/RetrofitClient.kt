package com.example.memall2.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {//crea un singolo singleton, come univoca stanza

    private const val BASE_URL = "https://api.themoviedb.org/3/"//indirizzo di base
    private const val OPENWEATHER_BASE_URL = "https://api.openweathermap.org/"

    //logger per vedere le chiamate API nel Logcat (essenziale per il debug)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {//per debug
        level = HttpLoggingInterceptor.Level.BODY//mostra nel log le varie proprietà
    }

    //client OkHttp che userà il  logger
    private val httpClient = OkHttpClient.Builder()//apre la connessione del client
        .addInterceptor(loggingInterceptor)//controllo da perte del logger
        .build()

    /**
     * L'istanza di Retrofit, creata  (by lazy) solo quando serve la prima volta.
     * configurata con l'URL di base, il client OkHttp e il converter Gson.
     */
    val instance: Retrofit by lazy {//costruiscilo quando richiesto
        Retrofit.Builder()
            .baseUrl(BASE_URL)//ricorda il riferimento
            .addConverterFactory(GsonConverterFactory.create())//la converte da json a kotlin
            .client(httpClient)//usa okhttp
            .build()
    }

    private val openWeatherRetrofit by lazy {
        Retrofit.Builder()
            .baseUrl(OPENWEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val openWeatherApiService: OpenWeatherApiService by lazy {
        openWeatherRetrofit.create(OpenWeatherApiService::class.java)
    }
}