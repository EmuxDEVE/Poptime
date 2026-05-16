package com.example.memall2


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import model.Film


class ModifyMovieFragment: Fragment() {
    //variabili da utilizzare dopo all'interno della classe per cambiare i dati
    private lateinit var etitolo: EditText
    private lateinit var edescrizione: EditText
    private lateinit var egenere: EditText
    private lateinit var eannoUscita: EditText
    private lateinit var econChi: EditText
    private lateinit var edove: EditText
    private lateinit var equando: EditText
    private lateinit var statoSpinner: Spinner
    private lateinit var bottoneSalva: Button
    private lateinit var bottoneCancella: Button


    private var filmId: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.modify_movie_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //freccia indietro e titolo toolbar

        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Modifica film"

    //recupera l'id del film se non nullo
        filmId = arguments?.getString("filmId")

    //id nullo mostra breve messaggio
        if (filmId == null) {
            Toast.makeText(requireContext(), "ID film mancante", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        //collego i dati dall'xml
        etitolo = view.findViewById(R.id.etTitolo)
        edescrizione= view.findViewById(R.id.etDescrizione)
        egenere = view.findViewById(R.id.etGenere)
        eannoUscita = view.findViewById(R.id.etAnnoUscita)
        econChi = view.findViewById(R.id.etConChi)
        edove = view.findViewById(R.id.etDove)
        equando = view.findViewById(R.id.etQuando)
        statoSpinner = view.findViewById(R.id.spinnerStato)
        bottoneSalva = view.findViewById(R.id.btnSalva)
        bottoneCancella = view.findViewById(R.id.btnCanc)

        //uso spinner con array con stati da strings.xml
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.stati_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            statoSpinner.adapter = adapter
        }

        caricadatiFilm()

        bottoneSalva.setOnClickListener {
            salva()
        }
        bottoneCancella.setOnClickListener {
            cancella()
        }
    }

//carica i dati dal db
    private fun caricadatiFilm() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore


        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .document(filmId!!)
            .get()
            .addOnSuccessListener { doc ->
                val film = doc.toObject(Film::class.java)
                film?.let {
                    etitolo.setText(it.titolo)
                    edescrizione.setText (it.descrizione)
                    egenere.setText(it.genere)
                    eannoUscita.setText(it.annoUscita)
                    econChi.setText(it.conChi)
                    edove.setText(it.doveVederlo)
                    equando.setText(it.quando)

                   //trovare posozione elemento array e impostarlo nello spinner
                    val pos = resources.getStringArray(R.array.stati_array).indexOf(it.stato)
                    if (pos != -1) statoSpinner.setSelection(pos)
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel caricamento", Toast.LENGTH_SHORT).show()
            }
    }


    private fun salva() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        //validazione dei campi obbligatori
        if (
            etitolo.text.isNullOrBlank() ||
            edescrizione.text.isNullOrBlank() ||
            egenere.text.isNullOrBlank() ||
            eannoUscita.text.isNullOrBlank() ||
            econChi.text.isNullOrBlank() ||
            edove.text.isNullOrBlank()
        ) {
            Toast.makeText(requireContext(), "Compila tutti i campi", Toast.LENGTH_SHORT).show()
            return
        }

        //validazione anno (deve essere esattamente 4 cifre)
        val annoText = eannoUscita.text.toString()
        if (!annoText.matches(Regex("\\d{4}"))) {
            Toast.makeText(requireContext(), "Inserisci un anno valido di 4 cifre", Toast.LENGTH_SHORT).show()
            return
        }
        //validazione anno maggiore o uguale anno prima uscita al cinema della storia
        val anno = annoText.toInt()
        if (anno < 1895) {
            Toast.makeText(requireContext(), "L'anno deve essere dal 1895 in poi (anno del primo film proiettato)", Toast.LENGTH_SHORT).show()
            return
        }

        //validazione data "quando" (formato yyyy-MM-dd)
        val quandoText = equando.text.toString()
        if (quandoText.isNotBlank()) {
            if (!quandoText.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                Toast.makeText(requireContext(), "Data non valida. Usa il formato yyyy-MM-dd", Toast.LENGTH_SHORT).show()
                return
            }

            val parts = quandoText.split("-")
            val annoQuando = parts[0].toIntOrNull()
            val mese = parts[1].toIntOrNull()
            val giorno = parts[2].toIntOrNull()

            if (annoQuando == null || annoQuando < 1895) {
                Toast.makeText(requireContext(), "La data deve essere dal 1895 in poi (anno del primo film proiettato)", Toast.LENGTH_SHORT).show()
                return
            }

            if (mese == null || mese !in 1..12 || giorno == null || giorno !in 1..31) {
                Toast.makeText(requireContext(), "Mese o giorno non valido", Toast.LENGTH_SHORT).show()
                return
            }
        }


        //aggiornamenti da mandare a firebase
        val aggiornamenti = mapOf(
            "titolo" to etitolo.text.toString(),
            "descrizione" to edescrizione.text.toString(),
            "genere" to egenere.text.toString(),
            "annoUscita" to eannoUscita.text.toString(),
            "conChi" to econChi.text.toString(),
            "doveVederlo" to edove.text.toString(),
            "quando" to equando.text.toString(),
            "stato" to statoSpinner.selectedItem.toString()
        )

        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .document(filmId!!)
            .update(aggiornamenti)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Film aggiornato!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel salvataggio", Toast.LENGTH_SHORT).show()
            }
    }
    private fun cancella() {
    val uid = Firebase.auth.currentUser?.uid ?: return
    val db = Firebase.firestore
    db.collection("utenti")
        .document(uid)
        .collection("watchlist")
        .document(filmId!!)
        .delete()
        .addOnSuccessListener {
            Toast.makeText(requireContext(), "Film eliminato!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            findNavController().popBackStack()
        }
        .addOnFailureListener { e ->
            Toast.makeText(requireContext(), "Errore durante l'eliminazione: ${e.message}", Toast.LENGTH_LONG).show()
        }

     }
}



