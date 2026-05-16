package com.example.memall2.data
//mappare la risposta JSON dell’API di TMDB relativa ai provider di visione
import com.google.gson.annotations.SerializedName
//risposta API di TMDB: mappa regioni (es. IT, US) ai provider disponibili
data class WatchProvidersResponse(
    @SerializedName("results")
    val results: Map<String, WatchProviderRegion>
)
//per una singola regione: provider divisi per tipo (streaming, noleggio, acquisto)
data class WatchProviderRegion(
    @SerializedName("flatrate")
    val flatrate: List<WatchProvider>?,

    @SerializedName("rent")
    val rent: List<WatchProvider>?,

    @SerializedName("buy")
    val buy: List<WatchProvider>?
)
//dati di un singolo provider (id e nome)
data class WatchProvider(
    @SerializedName("provider_id")
    val providerId: Int,

    @SerializedName("provider_name")
    val providerName: String
)
