package com.example.memall2

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.widget.SearchView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.firebase.ui.auth.AuthUI
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import android.widget.ImageButton
import com.example.memall2.adapter.MovieAdapter
import model.Film


class AllMoviesFragment : Fragment(),View.OnClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MovieAdapter
    private lateinit var emptyMessageTextView: TextView
    private lateinit var fabAddMovie: Button
    private var fullFilmList: List<Film> = listOf() //lista di tutti i film nel db


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.all_movies_fragment, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
     //nascondi la freccia
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(false)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "PopTime"

        recyclerView = view.findViewById(R.id.rv)

        //crea instanza movieadpater
        adapter = MovieAdapter { film ->
            val action = AllMoviesFragmentDirections
                .actionAllMoviesFragmentToMovieDetailFragment(film.id)
            findNavController().navigate(action)
        }

       //imposta la recycleview
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        emptyMessageTextView = view.findViewById(R.id.empty_view)

        fabAddMovie = view.findViewById(R.id.add_btn)

        fabAddMovie.setOnClickListener(this)


       //logout
        val logoutBtn: Button = view.findViewById(R.id.logout_btn)
        logoutBtn.setOnClickListener {
            AuthUI.getInstance()
                .signOut(requireContext())
                .addOnCompleteListener {
                    val intent = Intent(requireContext(), WelcomeActivity::class.java)
                    startActivity(intent)
                }
        }

        caricaTuttiIFilm()
         //recupero id utente
        val uid = Firebase.auth.currentUser?.uid
        Log.d("FIREBASE_UID", "Il mio UID è: $uid")


        val searchView = view.findViewById<SearchView>(R.id.search_view)
        //assegna listener alla serachview
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            //quando si clicca cerca
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }
            //quando il testo cambia
            override fun onQueryTextChange(newText: String?): Boolean {
                filterFilmList(newText)
                return true
            }
        })

        val favoriteBtn: ImageButton = view.findViewById(R.id.favorite_btn)
        favoriteBtn.setOnClickListener {
            // Usa l'azione definita nel nav_graph per navigare
            findNavController().navigate(R.id.action_allMoviesFragment_to_favoriteFragment)
        }

        val recommendationBtn: Button = view.findViewById(R.id.recommendation_btn)
        recommendationBtn.setOnClickListener {
            findNavController().navigate(R.id.action_allMoviesFragment_to_recommendationFragment)
        }

    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.add_btn -> {
                findNavController().navigate(R.id.action_allMoviesFragment_to_addMovieFragment)
            }
        }
    }
    //prende i film dal db e li carica nell'adapter
    private fun caricaTuttiIFilm() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .get()
            .addOnSuccessListener { result ->
                val filmList = result.map { doc ->
                    val film = doc.toObject(Film::class.java)
                    film.id = doc.id  //assegna l'id del documento Firestore
                    film
                }

                fullFilmList = filmList


                if (filmList.isEmpty()) {
                    emptyMessageTextView.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyMessageTextView.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.submitList(filmList)
                }
            }
            .addOnFailureListener {
                Log.e("Firestore", "Errore caricamento film", it)
            }


    }
    private fun filterFilmList(query: String?) {
        val filteredList = if (query.isNullOrBlank()) {
            fullFilmList//se vuoto ritorna tutta la lista
        } else {
            fullFilmList.filter {//esegue la query ignorando minuscolo o maiuscolo
                it.titolo.contains(query, ignoreCase = true) ||
                        it.genere.contains(query, ignoreCase = true) ||
                        it.descrizione.contains(query, ignoreCase = true) ||
                        it.annoUscita.contains(query, ignoreCase = true) ||
                        it.doveVederlo.contains(query, ignoreCase = true) ||
                        it.conChi.contains(query, ignoreCase = true)

            }
        }
        adapter.submitList(filteredList)
    }


}