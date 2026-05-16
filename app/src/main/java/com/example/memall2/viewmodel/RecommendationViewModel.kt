package com.example.memall2.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memall2.mapping.MappingCriteria
import com.example.memall2.mapping.RecommendationMapper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import model.Film
import com.example.memall2.BuildConfig
import com.example.memall2.network.RetrofitClient


class RecommendationViewModel : ViewModel() {

    private val _raccomandazioni = MutableLiveData<List<Film>>()
    val raccomandazioni: LiveData<List<Film>> = _raccomandazioni

    private val _erroreEvent = MutableLiveData<String?>()
    val erroreEvent: LiveData<String?> = _erroreEvent

    //LiveData per lo stato di caricamento
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading


    //funzione per il meteo
    fun ottieniConsigliPerMeteo(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            try {
                android.util.Log.i("WeatherLog", "Richiesta meteo con lat=$latitude, lon=$longitude")
                //forza le coordinate a genova:
                val genovaLat =  44.407145
                 val genovaLon = 8.934738
                //chiama l'API di OpenWeatherMap
                val weatherResponse = RetrofitClient.openWeatherApiService.getCurrentWeather(
                    //latitude = latitude,
                    //longitude = longitude,
                    latitude = genovaLat,    //usa coordinate fisse(sennò l'emulatore è in California)
                    longitude = genovaLon,
                    apiKey = BuildConfig.OPENWEATHER_API_KEY
                )//TOGLI LE RIGHE SOTTO PER COORDINATE GIUSTE
                //val responseBody = RetrofitClient.openWeatherApiService
                    //.getCurrentWeather(latitude, longitude, BuildConfig.OPENWEATHER_API_KEY)

               // android.util.Log.i("WeatherDebug", "JSON completo: $responseBody")


                //estrai la condizione meteo principale
                val weatherCondition = weatherResponse.weather.firstOrNull()?.main
                if (weatherCondition == null) {
                    _erroreEvent.postValue("Impossibile determinare le condizioni meteo.")
                    return@launch
                }
                android.util.Log.i(
                    "WeatherLog",
                    "Main: $weatherCondition | Description: ${weatherResponse.weather.firstOrNull()?.description}"
                )

                //trova i criteri corrispondenti nella mappa
                val criteri = RecommendationMapper.weatherToCriteria[weatherCondition]
                if (criteri == null) {
                    _erroreEvent.postValue("Nessun suggerimento per il meteo attuale ($weatherCondition).")
                    _raccomandazioni.postValue(emptyList())
                    return@launch
                }
                android.util.Log.i("WeatherLog", "================ METEO LOG ================")
                android.util.Log.i("WeatherLog", "Meteo rilevato: $weatherCondition")
                android.util.Log.i("WeatherLog", "Criteri usati - Generi: ${criteri.genres.joinToString()}")
                android.util.Log.i("WeatherLog", "Criteri usati - Keywords: ${criteri.keywordNames.joinToString()}")
                android.util.Log.i("WeatherLog", "=========================================")
                android.util.Log.i("WeatherLog", "Weather list: ${weatherResponse.weather.joinToString { it.main }}")


                //esegui la ricerca con la tua logica a punteggio esistente
                eseguiRicercaConCriteri(criteri, "il meteo di oggi ($weatherCondition)")

            } catch (e: Exception) {
                _erroreEvent.postValue("Errore nel recuperare i dati meteo: ${e.message}")
            }

        }
    }

    fun ottieniConsigliPerMood(umoreScelto: String) {
        viewModelScope.launch {


                val criteri = RecommendationMapper.moodToCriteria[umoreScelto]
                if (criteri == null) {
                    _erroreEvent.postValue("Mood non riconosciuto.")
                    _raccomandazioni.postValue(emptyList())
                    return@launch
                }
                eseguiRicercaConCriteri(criteri, "questo umore")

        }
    }

    fun ottieniConsigliPerSituazione(situazioneScelta: String) {
        viewModelScope.launch {

                val criteri = RecommendationMapper.situationToCriteria[situazioneScelta]
                if (criteri == null) {
                    _erroreEvent.postValue("Situazione non riconosciuta.")
                    _raccomandazioni.postValue(emptyList())
                    return@launch
                }

                eseguiRicercaConCriteri(criteri, "questa situazione")

        }
    }

    private suspend fun eseguiRicercaConCriteri(criteri: MappingCriteria, contesto: String) {
        //leggi la watchlist una volta
        val tuttaLaWatchlist = ottieniTuttaLaWatchlist()
        if (tuttaLaWatchlist.isEmpty()) {
            _erroreEvent.postValue("La tua watchlist è vuota.")
            _raccomandazioni.postValue(emptyList())
            return
        }

        val filmConPunteggio = tuttaLaWatchlist.mapNotNull { film ->
            var score = 0

            //punteggo positivo per genere
            if (criteri.genres.contains(film.genere)) {
                score += 2
            }
            //punteggio positivo in base alle keywords
            val matchingKeywordsId = film.keywordIds.intersect(criteri.keywordIds.toSet()).size
            score += matchingKeywordsId * 4
            val matchingNames = film.keywordNames.count { filmKeyword ->
                criteri.keywordNames.any { criterioKeyword ->
                    filmKeyword.equals(criterioKeyword, ignoreCase = true)
                }
            }
            score += matchingNames * 3
            //punteggio negativo per keywords in contrasto con il mood o la situazione
            if (criteri.negativeKeywordNames.isNotEmpty()) {
                val negativeMatches = film.keywordNames.count { filmKeyword ->
                    criteri.negativeKeywordNames.any { negativeKeyword ->
                        filmKeyword.equals(negativeKeyword, ignoreCase = true)
                    }
                }
                //applica una forte penalità per ogni keyword negativa trovata
                if (negativeMatches > 0) {
                    score -= negativeMatches * 10 // Penalità pesante
                }
            }


            //se non ha ottenuto alcun punteggio o è negativo, viene scartato
            if (score <= 0) { // Modificato per includere i punteggi negativi
                return@mapNotNull null
            }


            //bonus per diversità di criteri matchati
            var criteriMatchati = 0
            if (matchingKeywordsId > 0) criteriMatchati++
            if (matchingNames > 0) criteriMatchati++
            if (criteri.genres.contains(film.genere)) criteriMatchati++

            val bonus = when (criteriMatchati) {
                3 -> 5
                2 -> 3
                else -> 0
            }
            score += bonus

            //assegna il punteggio al film e restituiscilo
            film.apply { recommendationScore = score }

        }.filter { it.recommendationScore > 0 } //tieni solo i film che hanno ottenuto un punteggio
            .sortedByDescending { it.recommendationScore } //ordina la lista

        if (filmConPunteggio.isEmpty()) {
            _erroreEvent.postValue("Nessun film trovato per $contesto.")
        }


        android.util.Log.d("RecommendationDebug", "--- CLASSIFICA FINALE PER: $contesto ---")
        filmConPunteggio.forEach { film ->
            android.util.Log.d(
                "RecommendationDebug",
                "Film: ${film.titolo} | Score: ${film.recommendationScore} | Genere: ${film.genere} | Keywords: ${film.keywordNames.joinToString(", ")}"
            )
        }
        android.util.Log.d("RecommendationDebug", "--------------------------------------------------")

        _raccomandazioni.postValue(filmConPunteggio)
    }

    //funzione helper per ottenere tutti i film
    private suspend fun ottieniTuttaLaWatchlist(): List<Film> {
        val uid = Firebase.auth.currentUser?.uid ?: return emptyList()
        return try {
            Firebase.firestore.collection("utenti").document(uid).collection("watchlist")
                .get().await().toObjects(Film::class.java)
        } catch (e: Exception) {
            _erroreEvent.postValue("Errore nel caricare la watchlist: ${e.message}")
            emptyList()
        }
    }

    fun clearResults() {
        _raccomandazioni.value = emptyList()
    }

    fun onErrorShown() {
        _erroreEvent.value = null
    }
}