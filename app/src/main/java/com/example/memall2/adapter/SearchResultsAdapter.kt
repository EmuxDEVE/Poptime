package com.example.memall2.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.memall2.R
import com.example.memall2.data.MovieBrief

//adapter della recyclerView che mostra i risultati della ricerca dei film
class SearchResultsAdapter(
    //funzione lambda che viene chiamata quando un film viene cliccato
    private val onMovieClicked: (MovieBrief) -> Unit
) : RecyclerView.Adapter<SearchResultsAdapter.ViewHolder>() {

    //lista dei film da visualizzare (inizialmente vuota)
    private var movies = emptyList<MovieBrief>()

    //viewholder che rappresenta il singolo elemento della lista
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        //riferimento al textview per il titolo del film
        val title: TextView = view.findViewById(R.id.item_movie_title)
        //riferimento al textview per l'anno di uscita del film
        val year: TextView = view.findViewById(R.id.item_movie_year)
    }

    //metodo che crea un nuovo viewholder "gonfiando" il layout xml dell'item
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_result, parent, false)
        return ViewHolder(view)
    }

    //metodo che "lega" i dati del film al viewholder (titolo, anno, click)
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]
        holder.title.text = movie.title
        // prende solo i primi 4 caratteri della data (anno), se non c’è mostra "N.D."
        holder.year.text = if (!movie.releaseDate.isNullOrEmpty()) {
            movie.releaseDate.substring(0, minOf(4, movie.releaseDate.length))
        } else {
            "N.D."
        }
        // quando l’utente clicca sul film, richiama la lambda passata al costruttore
        holder.itemView.setOnClickListener {
            onMovieClicked(movie)
        }
    }

    //metodo che dice alla recyclerView quanti elementi mostrare
    override fun getItemCount() = movies.size

    //metodo per aggiornare la lista dei film e notificare la recyclerView
    fun submitList(movieList: List<MovieBrief>) {
        movies = movieList
        notifyDataSetChanged()
    }
}
