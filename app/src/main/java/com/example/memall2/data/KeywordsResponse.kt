package com.example.memall2.data
//KeywordsResponse rappresenta la risposta con l’id del film e la lista di Keyword.
import com.google.gson.annotations.SerializedName

data class KeywordsResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("keywords")
    val keywords: List<Keyword>
)

data class Keyword(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String
)
