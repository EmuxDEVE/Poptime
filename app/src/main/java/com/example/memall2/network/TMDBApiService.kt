package com.example.memall2.network


import com.example.memall2.data.KeywordsResponse
import com.example.memall2.data.MovieDetail
import com.example.memall2.data.MovieSearchResponse
import com.example.memall2.data.WatchProvidersResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
//elenca le informazioni che voglio ottenere dal db
interface TMDbApiService {//lista di operazioni possibili

    @GET("search/movie")//richiesta http di tipo hget(prende dati da server), con parte finale dell'URL
    suspend fun searchMovies(//funzione può essere messa in pausa e ripresa senza bloccare l'UI
        @Query("query") searchQuery: String,//prende la parte finale di searcQuery e la aggiunge all'URL
        @Query("api_key") apiKey: String = "42e2d283af59548dd3b4c5b71427766f",
        @Query("language") language: String = "it-IT"
    ): Response<MovieSearchResponse>//risposta in formato data class MovieSearchResponse in una Response che ha un esito positivo o negativo

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = "42e2d283af59548dd3b4c5b71427766f",
        @Query("language") language: String = "it-IT"
    ): Response<MovieDetail>

    @GET("movie/{movie_id}/keywords")
    suspend fun getMovieKeywords(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = "42e2d283af59548dd3b4c5b71427766f"
    ): Response<KeywordsResponse>

    @GET("movie/{movie_id}/watch/providers")
    suspend fun getWatchProviders(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): Response<WatchProvidersResponse>

}
//funzionamento retrofit:
//apiService.searchMovies(searchQuery = "Matrix", ...)
//retrofit legge il "menù" (TMDbApiService).
//vede le annotazioni: @GET("search/movie") e @Query("query").
//costruisce l'URL finale: https://api.themoviedb.org/3/search/movie?query=Matrix&api_key=LA_TUA_CHIAVE&language=it-IT
//passa questo URL al suo "operaio" (OkHttp) per eseguire la chiamata.
//quando arriva la risposta JSON, la passa al "traduttore" (Gson).
//gson crea un oggetto MovieSearchResponse riempiendolo con i dati del JSON.
//retrofit impacchetta tutto in un oggetto Response e  lo restituisce.