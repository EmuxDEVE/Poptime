package com.example.memall2.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memall2.BuildConfig
import com.example.memall2.data.*
import com.example.memall2.network.RetrofitClient
import com.example.memall2.network.TMDbApiService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import model.Film

class AddMovieViewModel : ViewModel() {

    //service retrofit per effettuare le chiamate http all'api
    private val apiService = RetrofitClient.instance.create(TMDbApiService::class.java)

    //livedata che contiene i risultati della ricerca film
    private val _searchResults = MutableLiveData<List<MovieBrief>>()
    val searchResults: LiveData<List<MovieBrief>> = _searchResults

    //livedata che contiene i dettagli di un film e le keyword associate
    private val _movieDataToFill = MutableLiveData<Pair<MovieDetail, List<Keyword>>>()
    val movieDataToFill: LiveData<Pair<MovieDetail, List<Keyword>>> = _movieDataToFill

    //livedata per comunicare gli errori al fragment (evento mostrato una sola volta)
    private val _errorEvent = MutableLiveData<String?>()
    val errorEvent: LiveData<String?> = _errorEvent

    private val _doveVederlo = MutableLiveData<String>()
    val doveVederlo: LiveData<String> = _doveVederlo


    fun searchMovie(query: String) {
        viewModelScope.launch {
            try {
                val response = apiService.searchMovies(
                    searchQuery = query,
                    apiKey = BuildConfig.TMDB_API_KEY
                )
                if (response.isSuccessful) {
                    val movies = response.body()?.movies ?: emptyList()
                    if (movies.isEmpty()) {
                        //gestione del caso in cui la ricerca non produce risultati
                        _errorEvent.postValue("Nessun film trovato per '$query'")
                    }
                    _searchResults.postValue(movies)
                } else {
                    //gestione di errori http (es. 401 chiave errata, 404 non trovato)
                    _errorEvent.postValue("Errore dalla ricerca: ${response.code()}")
                }
            } catch (e: Exception) {
                //gestione di errori di rete (es. no internet) o di parsing
                _errorEvent.postValue("Errore di connessione. Controlla la tua rete.")
            }
        }
    }




    fun getMovieDetailsAndKeywords(movieId: Int) {
        viewModelScope.launch {
            try {
                // uso async per chiamate parallele invece di sequenziali
                val detailsDeferred = async {
                    apiService.getMovieDetails(movieId, BuildConfig.TMDB_API_KEY)
                }
                val keywordsDeferred = async {
                    apiService.getMovieKeywords(movieId, BuildConfig.TMDB_API_KEY)
                }
                val providersDeferred = async {
                    apiService.getWatchProviders(movieId, BuildConfig.TMDB_API_KEY)
                }

                // attendo le chiamate
                val detailsResponse = detailsDeferred.await()
                val keywordsResponse = keywordsDeferred.await()
                val providersResponse = providersDeferred.await()

                if (detailsResponse.isSuccessful && keywordsResponse.isSuccessful && providersResponse.isSuccessful) {
                    val details = detailsResponse.body()!!
                    val keywords = keywordsResponse.body()?.keywords ?: emptyList()
                    val providers = providersResponse.body()?.results?.get("IT") // Filtra per Italia

                    // Costruisci stringa "dove vederlo"
                    val piattaforme = when {
                        providers?.flatrate?.isNotEmpty() == true -> providers.flatrate.map { it.providerName }
                        providers?.rent?.isNotEmpty() == true -> providers.rent.map { it.providerName }
                        providers?.buy?.isNotEmpty() == true -> providers.buy.map { it.providerName }
                        else -> emptyList()
                    }

                    val doveVederloStr = if (piattaforme.isNotEmpty()) {
                        piattaforme.joinToString(", ")
                    } else {
                        "Non disponibile"
                    }

                    // Pubblica il campo "dove vederlo"
                    _doveVederlo.postValue(doveVederloStr)

                    // costruisci l’URL completo del poster
                    val fullPosterUrl = details.posterPath?.let {
                        "https://image.tmdb.org/t/p/w500$it"
                    } ?: ""

                    // creo una copia di details con poster aggiornato
                    val detailsWithPoster = details.copy(posterPath = fullPosterUrl)

                    // passa dettagli e keywords
                    _movieDataToFill.postValue(Pair(detailsWithPoster, keywords))

                } else {
                    // gestione errori
                    if (!detailsResponse.isSuccessful) {
                        _errorEvent.postValue("Errore nel recuperare i dettagli: ${detailsResponse.code()}")
                    } else if (!keywordsResponse.isSuccessful) {
                        _errorEvent.postValue("Errore nel recuperare le keyword: ${keywordsResponse.code()}")
                    } else if (!providersResponse.isSuccessful) {
                        _errorEvent.postValue("Errore nel recuperare i provider: ${providersResponse.code()}")
                    }
                }
            } catch (e: Exception) {
                _errorEvent.postValue("Errore di connessione nel recupero dei dettagli.")
            }
        }
    }



    //funzione per "consumare" l'evento di errore una volta mostrato
    fun onErrorShown() {
        _errorEvent.value = null
    }
}