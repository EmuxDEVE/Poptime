package model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties

//atrributi del singolo film
@IgnoreExtraProperties
data class Film(
    var id: String = "",
    val titolo: String = "",
    val descrizione: String = "",
    val genere: String = "",
    val annoUscita: String="",
    val stato: String = "",//"Da Vedere", "Visto", "Prossimamente"
    val conChi: String = "",
    val doveVederlo: String = "",
    val quando: String = "",//formato: "yyyy-MM-dd"
    val idUtente: String = "",
    var immUrl: String? = null,
    var preferito: Boolean = false,
    val keywordNames: List<String> = emptyList(),
    val keywordIds: List<Int> = emptyList(),
    var posterUrl: String = "",//per salvare l'URL completo del poster
    @get:Exclude @set:Exclude
    var recommendationScore: Int = 0
)