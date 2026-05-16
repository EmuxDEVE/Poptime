package com.example.memall2


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import model.Film
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.random.Random //genera un ID notifica unico
import model.Promemoria


class PlanningFragment: Fragment() {
    //variabili da utilizzare dopo all'interno della classe per cambiare i dati
    private lateinit var dovePr: EditText
    private lateinit var quandoPr: EditText
    private lateinit var conChiPr: EditText
    private lateinit var messaggioPr: EditText
    private lateinit var bottoneSalvaPr: Button
    private lateinit var bottoneCancPr: Button
    private lateinit var numeroPr: TextView
    private lateinit var datePr: TextView
    private lateinit var oraPr: EditText




    private var filmId: String? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.planning_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //freccia indietro e titolo toolbar
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Aggiungi Promemoria"

        //recupera l'id del film se non nullo
        filmId = arguments?.getString("filmId")

        //id nullo mostra breve messaggio
        if (filmId == null) {
            Toast.makeText(requireContext(), "ID film mancante", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        //collego i dati dall'xml
        dovePr = view.findViewById(R.id.DovePr)
        quandoPr = view.findViewById(R.id.QuandoPr)
        conChiPr = view.findViewById(R.id.ConChiPr)
        messaggioPr = view.findViewById(R.id.MessaggioPr)
        bottoneSalvaPr = view.findViewById(R.id.BtnSalvaPr)
        bottoneCancPr = view.findViewById(R.id.BtnCancPr)
        numeroPr = view.findViewById(R.id.NumeroPr)
        datePr = view.findViewById(R.id.DatePr)
        oraPr = view.findViewById(R.id.OraPr)

        oraPr.setOnClickListener {
            //ottiene l'orario attuale per inizializzare il time picker al valore corrente
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)
            //crea il TimePickerDialog, un popup per selezionare un orario
            val timePicker = android.app.TimePickerDialog(requireContext(), { _, selectedHour, selectedMinute ->//prende ora e minuto inserito
                val ora = String.format("%02d:%02d", selectedHour, selectedMinute)//formatta l'orario in HH:mm
                oraPr.setText(ora)
            }, hour, minute, true)

            timePicker.show()//mostra a schermo
        }


        caricadatiFilm()
        caricaPromemoria()

        bottoneSalvaPr.setOnClickListener {
            salva()
        }
        bottoneCancPr.setOnClickListener {
            cancella()
        }
    }

    private var filmTitleForNotification: String? = null //titolo del film per la notifica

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
                    conChiPr.setText(it.conChi)
                    dovePr.setText(it.doveVederlo)
                    quandoPr.setText(it.quando)
                    filmTitleForNotification = it.titolo //salva il titolo per la notifica
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel caricamento", Toast.LENGTH_SHORT).show()
            }
    }



    private fun salva() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        // Validazione dei campi obbligatori
        if (
            conChiPr.text.isNullOrBlank() ||
            dovePr.text.isNullOrBlank() ||
            quandoPr.text.isNullOrBlank() ||
            oraPr.text.isNullOrBlank() ||
            messaggioPr.text.isNullOrBlank()
        ) {
            Toast.makeText(requireContext(), "Compila tutti i campi", Toast.LENGTH_SHORT).show()
            return
        }

        //validazione data "quando" (formato yyyy-MM-dd)
        val dataString = quandoPr.text.toString()
        if (!dataString.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
            Toast.makeText(requireContext(), "Data non valida. Usa il formato yyyy-MM-dd", Toast.LENGTH_SHORT).show()
            return
        }
        //validazione orario
        val oraString = oraPr.text.toString()
        if (!oraString.matches(Regex("\\d{2}:\\d{2}"))) {
            Toast.makeText(requireContext(), "Ora non valida. Usa il formato HH:mm", Toast.LENGTH_SHORT).show()
            return
        }

        //divide in 3 parti il quando e controlla che siano compilati
        val parts = dataString.split("-")
        val anno = parts[0].toIntOrNull()
        val mese = parts[1].toIntOrNull()
        val giorno = parts[2].toIntOrNull()

        if (anno == null || anno < 1895) {
            Toast.makeText(requireContext(), "La data deve essere dal 1895 in poi (anno del primo film proiettato)", Toast.LENGTH_SHORT).show()
            return
        }

        if (anno == null || mese == null || mese !in 1..12 || giorno == null || giorno !in 1..31) {
            Toast.makeText(requireContext(), "Data (anno, mese o giorno) non valida", Toast.LENGTH_SHORT).show()
            return
        }

        val aggiornamenti = mapOf(
            "conChi" to conChiPr.text.toString(),
            "doveVederlo" to dovePr.text.toString(),
            "quando" to dataString // Usa la stringa della data validata
        )

        val nuovoPr = Promemoria(
            filmId = filmId!!,
            conChiProm = conChiPr.text.toString(),
            doveProm = dovePr.text.toString(),
            quandoProm = dataString, // Usa la stringa della data validata
            oraProm = oraString,
            messaggio = messaggioPr.text.toString()
        )

        //aggiorna i dati del film
        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .document(filmId!!)
            .update(aggiornamenti)
            .addOnSuccessListener {
                //aggiungi il promemoria
                db.collection("utenti")
                    .document(uid)
                    .collection("watchlist")
                    .document(filmId!!)
                    .collection("promemoria")
                    .add(nuovoPr)
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Film e promemoria aggiornati!", Toast.LENGTH_SHORT).show()
                        caricaPromemoria()
                        scheduleNotification(
                            filmId!!, // Passa l'ID del film
                            filmTitleForNotification ?: "Film Sconosciuto",
                            dovePr.text.toString(),
                            messaggioPr.text.toString(),
                            dataString,// La data impostata
                            oraString
                        )
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Errore nel salvataggio promemoria", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nell'aggiornamento del film", Toast.LENGTH_SHORT).show()
            }
    }

    private fun scheduleNotification(
        filmId: String,
        filmTitle: String,
        doveVederlo: String,
        messaggio: String,
        dataString: String, //formato data
        oraString: String   //formato orario
    ) {
        val notificationId = Random.nextInt(1, 100000)
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        try {
            val date = formatter.parse(dataString)
            val calendar = Calendar.getInstance()

            date?.let {
                calendar.time = it

                //estrai ora e minuti dalla stringa "HH:mm"
                val oraParts = oraString.split(":")
                val ora = oraParts[0].toIntOrNull() ?: 12
                val minuti = oraParts[1].toIntOrNull() ?: 0

                //imposta l’orario nel calendario
                calendar.set(Calendar.HOUR_OF_DAY, ora)
                calendar.set(Calendar.MINUTE, minuti)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)

                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    Toast.makeText(requireContext(), "La data/ora del promemoria è nel passato. Notifica non impostata.", Toast.LENGTH_LONG).show()
                    return
                }
                //recupera il servizio di allarme
                val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
                //crea un Intent per inviare all'BroadcastReceiver
                val intent = Intent(requireContext(), NotificationReceiver::class.java).apply {
                    putExtra("filmTitle", filmTitle)
                    putExtra("doveVederlo", doveVederlo)
                    putExtra("messaggio", messaggio)
                    putExtra("notificationId", notificationId)
                    putExtra("filmId", filmId)
                }
                //crea un PendingIntent per l'Intent e imposta l'allarme
                val pendingIntent = PendingIntent.getBroadcast(
                    requireContext(),
                    notificationId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                //imposta l'allarme
                try {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Toast.makeText(requireContext(), "Notifica impostata per il $dataString alle $oraString", Toast.LENGTH_LONG).show()
                } catch (e: SecurityException) {
                    Toast.makeText(requireContext(), "Permessi mancanti per impostare allarmi", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }

        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Errore nella data/ora: ${e.message}", Toast.LENGTH_SHORT).show()
            e.printStackTrace()
        }
    }




    private fun cancella() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .document(filmId!!)
            .collection("promemoria")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val batch = db.batch()
                for (doc in querySnapshot.documents) {
                    batch.delete(doc.reference)
                }

                batch.commit()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Promemoria cancellati", Toast.LENGTH_SHORT).show()
                        caricaPromemoria()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Errore nella cancellazione", Toast.LENGTH_SHORT).show()
                    }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel recupero dei promemoria", Toast.LENGTH_SHORT).show()
            }
    }

    private fun caricaPromemoria() {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore

        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .document(filmId!!)
            .collection("promemoria")
            .get()
            .addOnSuccessListener { result ->
                val promemoriaList = result.mapNotNull { it.toObject(Promemoria::class.java) }//risultato della get, converte in oggetto Promemoria
                numeroPr.text = "Numero promemoria attuali: ${promemoriaList.size}"
                if (promemoriaList.isNotEmpty()) {
                    val dateList = promemoriaList.map { "${it.quandoProm} alle ${it.oraProm}" }
                    datePr.text = "Date promemoria:\n${dateList.joinToString("\n")}"
                } else {
                    datePr.text = "Nessuna data impostata."
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore nel caricamento promemoria", Toast.LENGTH_SHORT).show()
            }
    }



}



