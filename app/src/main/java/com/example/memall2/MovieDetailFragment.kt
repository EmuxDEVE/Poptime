package com.example.memall2

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.memall2.databinding.MovieDetailFragmentBinding
import viewmodel.MovieDetailViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import model.Film
import java.util.Locale

class MovieDetailFragment : Fragment() {
    //accede a elementi del layout
    private lateinit var binding: MovieDetailFragmentBinding
    //recupera argomenti passati via safe agrs
    private val args: MovieDetailFragmentArgs by navArgs()
    private val viewModel: MovieDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        //inizializza il binding
        binding = MovieDetailFragmentBinding.inflate(inflater, container, false)
        binding.viewModel = viewModel
        binding.lifecycleOwner = viewLifecycleOwner // viewLifecycleOwner per i Fragment
        return binding.root
    }
    //toolbar e pulsante indietro
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "Scheda film"
        }

        val filmId = args.filmId//argomento

        viewModel.film.observe(viewLifecycleOwner) { film ->
            film?.let {
                val imageView = binding.movieImageView

                if (it.posterUrl.isNotEmpty()) {
                    // Carica il poster da TMDB usando Glide
                    Glide.with(this)
                        .load(it.posterUrl)
                        .error(R.drawable.image_default) // solo se fallisce
                        .into(imageView)
                } else {
                    // Fallback al sistema attuale per genere
                    val resId = when (it.genere.trim().lowercase(Locale.ROOT)) {
                        "azione" -> R.drawable.azione
                        "avventura" -> R.drawable.avventura
                        "commedia" -> R.drawable.commedia
                        "dramma" -> R.drawable.drammatico
                        "fantascienza" -> R.drawable.fantascienza
                        "horror" -> R.drawable.horror
                        "romance" -> R.drawable.romantico
                        "thriller" -> R.drawable.thriller
                        "animazione" -> R.drawable.animazione
                        "fantasy" -> R.drawable.fantasy
                        "biografico" -> R.drawable.biografico
                        "musical" -> R.drawable.musical
                        "documentario" -> R.drawable.documentario
                        "guerra" -> R.drawable.guerra
                        "crime" -> R.drawable.crimine
                        "western" -> R.drawable.western
                        else -> R.drawable.image_default
                    }
                    imageView.setImageResource(resId)
                }

                imageView.visibility = View.VISIBLE

                //stato cuore
                val cuoreRes = if (it.preferito) R.drawable.ic_favorite else R.drawable.ic_favorite_border
                binding.btnFavorite.setImageResource(cuoreRes)

                //click per toggle preferito
                binding.btnFavorite.setOnClickListener { _ ->
                    val uid = Firebase.auth.currentUser?.uid ?: return@setOnClickListener
                    val db = Firebase.firestore
                    val nuovoStato = !it.preferito

                    db.collection("utenti")
                        .document(uid)
                        .collection("watchlist")
                        .document(it.id)
                        .update("preferito", nuovoStato)
                        .addOnSuccessListener {
                            // Aggiorna anche nel ViewModel
                            viewModel.setFilm(film.copy(preferito = nuovoStato))
                        }
                }
            }
        }

        //carica il film da Firestore e setta nel ViewModel
        dettaglioFilm(filmId)

        binding.btnModify.setOnClickListener {
            val action = MovieDetailFragmentDirections
                .actionMovieDetailFragmentToModifyMovieFragment(filmId)
            findNavController().navigate(action)
        }

        binding.btnProm.setOnClickListener {
            val action = MovieDetailFragmentDirections
                .actionMovieDetailFragmentToPlanningFragment(filmId)
            findNavController().navigate(action)
        }
    }

    private fun dettaglioFilm(filmId: String) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        db.collection("utenti").document(uid)
            .collection("watchlist").document(filmId)
            .get()
            .addOnSuccessListener { doc ->
                val film = doc.toObject(Film::class.java)
                film?.let { viewModel.setFilm(it) }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel caricamento", Toast.LENGTH_SHORT).show()
            }
    }
}