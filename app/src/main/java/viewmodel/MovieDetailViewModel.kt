package viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import model.Film

class MovieDetailViewModel : ViewModel() {
    //livedata per aggiornare i dati in automatico
    private val _film = MutableLiveData<Film>()//modificabile
    val film: LiveData<Film> get() = _film//solo lettura

    fun setFilm(film: Film) {
        _film.value = film
    }
}