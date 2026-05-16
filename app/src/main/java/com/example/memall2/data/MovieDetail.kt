package com.example.memall2.data

import com.google.gson.annotations.SerializedName

data class MovieDetail(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("overview")
    val overview: String,

    //campo per la data di uscita (può essere nullo, quindi String?)
    @SerializedName("release_date")
    val releaseDate: String?,

    //campo per la lista di generi
    @SerializedName("genres")
    val genres: List<Genre>,
    //poster
    @SerializedName("poster_path")
    val posterPath: String?
)

//nuova data class per rappresentare un singolo oggetto Genere
data class Genre(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String
)