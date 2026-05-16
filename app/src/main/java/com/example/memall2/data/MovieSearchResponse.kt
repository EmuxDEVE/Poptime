package com.example.memall2.data

//retrofit riceve una risposta JSON.
//gson la traduce in un oggetto Kotlin seguendo la forma di queste classi.
import com.google.gson.annotations.SerializedName
//serve per la ricerca film perché TMDB risponde con un json
data class MovieSearchResponse(
    @SerializedName("results")
    val movies: List<MovieBrief>
)

data class MovieBrief(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("poster_path")
    val posterPath: String?,
    @SerializedName("release_date")
    val releaseDate: String?
)
