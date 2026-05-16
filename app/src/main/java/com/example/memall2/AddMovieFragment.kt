package com.example.memall2




import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.memall2.adapter.SearchResultsAdapter
import com.example.memall2.data.Keyword
import com.example.memall2.viewmodel.AddMovieViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import model.Film



class AddMovieFragment: Fragment() {
    //variabili da utilizzare dopo all'interno della classe per inserire i dati
    private lateinit var ititolo: EditText
    private lateinit var idescrizione: EditText
    private lateinit var igenere: EditText
    private lateinit var iannoUscita: EditText
    private lateinit var iconChi: EditText
    private lateinit var idove: EditText
    private lateinit var iquando: EditText
    private lateinit var statoSpinner: Spinner
    private lateinit var bottoneSalva: Button

    //Poster
    private var posterUrlFetched: String = ""


    private lateinit var viewModel: AddMovieViewModel
    private lateinit var searchResultsAdapter: SearchResultsAdapter
    private lateinit var btnCerca: ImageButton
    private lateinit var rvSearchResults: RecyclerView
    private var keywordsFetched: List<Keyword> = emptyList() //per salvare le keyword


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.add_movie_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //inizializza il ViewModel
        viewModel = ViewModelProvider(this).get(AddMovieViewModel::class.java)


        //freccia indietro e titolo toolbar
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Inserisci il film"


        //collego i dati dall'xml
        ititolo = view.findViewById(R.id.etTitolo)
        idescrizione = view.findViewById(R.id.etDescrizione)
        igenere = view.findViewById(R.id.etGenere)
        iannoUscita = view.findViewById(R.id.etAnnoUscita)
        iconChi = view.findViewById(R.id.etConChi)
        idove = view.findViewById(R.id.etDove)
        iquando = view.findViewById(R.id.etQuando)
        statoSpinner = view.findViewById(R.id.spinnerStato)
        bottoneSalva = view.findViewById(R.id.btnSalva)
        btnCerca = view.findViewById(R.id.btnCerca)
        rvSearchResults = view.findViewById(R.id.rvSearchResults)


        //popolo lo  spinner con array di stati da strings.xml
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.stati_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            statoSpinner.adapter = adapter
        }
        //Setup della RecyclerView
        setupRecyclerView()

        // Setup degli Observer
        observeViewModel()

        // Listener per il pulsante di ricerca
        btnCerca.setOnClickListener {
            val query = ititolo.text.toString()
            if (query.isNotBlank()) {
                viewModel.searchMovie(query)
                rvSearchResults.visibility = View.VISIBLE // Mostra la lista
            }
        }

        viewModel.doveVederlo.observe(viewLifecycleOwner) { piattaforme ->
            idove.setText(piattaforme) // idove = il tuo EditText/TextView del campo "Dove Vederlo"
        }

        bottoneSalva.setOnClickListener {
            salva()
        }
    }

    private fun salva() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        //validazione dei campi obbligatori
        if (
            ititolo.text.isNullOrBlank() ||
            idescrizione.text.isNullOrBlank() ||
            igenere.text.isNullOrBlank() ||
            iannoUscita.text.isNullOrBlank() ||
            iconChi.text.isNullOrBlank() ||
            idove.text.isNullOrBlank()
        ) {
            Toast.makeText(requireContext(), "Compila tutti i campi", Toast.LENGTH_SHORT).show()
            return
        }

        //validazione anno (deve essere esattamente 4 cifre)
        val annoText = iannoUscita.text.toString()
        if (!annoText.matches(Regex("\\d{4}"))) {
            Toast.makeText(
                requireContext(),
                "Inserisci un anno valido di 4 cifre",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        //validazione anno maggiore o uguale anno prima uscita al cinema della storia
        val anno = annoText.toInt()
        if (anno < 1895) {
            Toast.makeText(
                requireContext(),
                "L'anno deve essere dal 1895 in poi (anno del primo film proiettato)",
                Toast.LENGTH_SHORT
            ).show()
            return
        }


        //validazione data "quando" (formato yyyy-MM-dd)
        val quandoText = iquando.text.toString()
        if (quandoText.isNotBlank()) {
            if (!quandoText.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                Toast.makeText(
                    requireContext(),
                    "Data non valida. Usa il formato yyyy-MM-dd",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            val parts = quandoText.split("-")
            val annoQuando = parts[0].toIntOrNull()
            val mese = parts[1].toIntOrNull()
            val giorno = parts[2].toIntOrNull()

            if (annoQuando == null || annoQuando < 1895) {
                Toast.makeText(
                    requireContext(),
                    "La data deve essere dal 1895 in poi (anno del primo film proiettato)",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            if (mese == null || mese !in 1..12 || giorno == null || giorno !in 1..31) {
                Toast.makeText(requireContext(), "Mese o giorno non valido", Toast.LENGTH_SHORT)
                    .show()
                return
            }
        }

        //salva i dati del film inserito
        val filmInserito = Film(
            id = "",
            titolo = ititolo.text.toString(),
            descrizione = idescrizione.text.toString(),
            genere = igenere.text.toString(),
            annoUscita = iannoUscita.text.toString(),
            stato = statoSpinner.selectedItem.toString(),
            conChi = iconChi.text.toString(),
            doveVederlo = idove.text.toString(),
            quando = iquando.text.toString(),
            idUtente = uid,
            keywordIds = keywordsFetched.map { it.id },
            keywordNames = keywordsFetched.map { it.name },
            //poster
            posterUrl = posterUrlFetched

        )

        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .add(filmInserito)
            .addOnSuccessListener { docRef ->
                docRef.update("id", docRef.id)
                Toast.makeText(requireContext(), "Film aggiornato!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel salvataggio", Toast.LENGTH_SHORT)
                    .show()
            }

    }

    private fun setupRecyclerView() {
        searchResultsAdapter = SearchResultsAdapter { selectedMovie ->
            //l'utente ha cliccato su un film, ora recuperiamo i dettagli
            viewModel.getMovieDetailsAndKeywords(selectedMovie.id)
            rvSearchResults.visibility = View.GONE //nascondi la lista
            ititolo.clearFocus() //nascondi la tastiera
        }
        rvSearchResults.layoutManager = LinearLayoutManager(requireContext())
        rvSearchResults.adapter = searchResultsAdapter
    }

    private fun observeViewModel() {
        //osserva i risultati della ricerca
        viewModel.searchResults.observe(viewLifecycleOwner) { movies ->
            searchResultsAdapter.submitList(movies)
        }

        //osserva i dettagli del film selezionato e pre-compila il form
        viewModel.movieDataToFill.observe(viewLifecycleOwner) { (details, keywords) ->
            ititolo.setText(details.title)
            idescrizione.setText(details.overview)

            val year = details.releaseDate?.split("-")?.firstOrNull() ?: ""
            iannoUscita.setText(year)

            val primoGenere = details.genres.firstOrNull()?.name ?: "Sconosciuto"
            igenere.setText(primoGenere)

            keywordsFetched = keywords
            //poster
            posterUrlFetched = details.posterPath ?: ""

        }
        viewModel.doveVederlo.observe(viewLifecycleOwner) { piattaforme ->
            idove.setText(piattaforme)
        }
    }
}
