package com.example.memall2.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.memall2.R
import com.google.android.material.card.MaterialCardView
import model.Film
import java.util.Locale

class MovieAdapter(private val onClick: (Film) -> Unit) : RecyclerView.Adapter<MovieAdapter.MovieViewHolder>() {
    //onClick è il listener di click per gli elementi della tua lista di film
    //lista dei film nell'adapter
    private var films = listOf<Film>()

    //collega i dati del Film ai View nel layout item_movie.xml
    inner class MovieViewHolder(itemView: View, private val onClick: (Film) -> Unit) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.movie_card)
        private val titleTextView: TextView = itemView.findViewById(R.id.movie_title)
        private val yearTextView: TextView = itemView.findViewById(R.id.movie_year)
        private val descriptionTextView: TextView = itemView.findViewById(R.id.movie_description)
        private val genreStateTextView: TextView = itemView.findViewById(R.id.movie_genre_state)
        private val genreColorIndicator: View = itemView.findViewById(R.id.genre_color_indicator)
        private var currentFilm: Film? = null

        init {
            //imposta un listener di click per l'intero elemento della lista (il "pannello")
            itemView.setOnClickListener {
                currentFilm?.let {
                    onClick(it) //invocata la lambda con il Film cliccato
                }
            }
        }

        fun bind(film: Film) {
            currentFilm = film
            titleTextView.text = film.titolo
            yearTextView.text = film.annoUscita
            descriptionTextView.text = film.descrizione
            genreStateTextView.text = "Genere: ${film.genere} | Stato: ${film.stato}"

            //assegna il colore in base al genere
            val genreColor = when (film.genere.trim().lowercase(Locale.ROOT)) {
                "azione" -> Color.parseColor("#0000FF") // blue
                "avventura" -> Color.parseColor("#40E0D0") // turquoise
                "commedia" -> Color.parseColor("#FFFF00") // yellow
                "dramma" -> Color.parseColor("#808080") // grey
                "fantascienza" -> Color.parseColor("#006400") // green
                "horror" -> Color.parseColor("#FF0000") // red
                "romance" -> ContextCompat.getColor(itemView.context, R.color.pink)
                "thriller" -> Color.parseColor("#800080") // purple
                "animazione" -> Color.parseColor("#00FFFF") // aqua
                "fantasy" -> ContextCompat.getColor(itemView.context, R.color.orange)
                "biografico" -> Color.parseColor("#008080") // teal
                "musical" -> Color.parseColor("#00FF00") // lime
                "documentario" -> Color.parseColor("#FFD700") // gold
                "guerra" -> Color.parseColor("#660000") // maroon
                "crime" -> Color.parseColor("#68228B") // indigo
                "western" -> Color.parseColor("#434343") // dark gray

                else -> Color.parseColor("#FFFFFF") // white
            }


            genreColorIndicator.setBackgroundColor(genreColor)
            cardView.strokeColor = genreColor
        }
    }

    //nuova "vista" per un elemento.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movie, parent, false) // layout del singolo elemento
        return MovieViewHolder(view, onClick)
    }

    //lega i dati di un film al MovieViewHolder in una specifica posizione.
    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val film = films[position] //ottiene il film dalla lista interna in base alla posizione
        holder.bind(film) //per visualizzare i dati
    }

    //numero totale di elementi nella lista.
    override fun getItemCount(): Int = films.size

    //aggiorna la lista dei film nell'Adapter
    fun submitList(newFilms: List<Film>) {
        films = newFilms.sortedBy { it.titolo.lowercase() }
        notifyDataSetChanged()
    }

    //aggiorna la lista dei film mantenendo l'ordine originale (per le raccomandazioni)
    fun submitListWithCustomOrder(newFilms: List<Film>) {
        films = newFilms
        notifyDataSetChanged()
    }
}