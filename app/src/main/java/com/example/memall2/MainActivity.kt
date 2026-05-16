package com.example.memall2

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import com.example.memall2.network.RetrofitClient
import com.example.memall2.network.TMDbApiService
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.launch
import model.Film

class MainActivity : AppCompatActivity() {
    companion object {
        const val CHANNEL_ID = "PROMEMORIA_CHANNEL"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        setSupportActionBar(findViewById(R.id.my_toolbar))



        // carica la watchlist e stampa nel log
        caricaWatchlist { lista ->
            for ((id, film) in lista) {
                Log.d("WATCHLIST", "ID: $id | Titolo: ${film.titolo} | Stato: ${film.stato}")
            }
        }


        createNotificationChannel()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0
            )
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return when (item.itemId) {
            R.id.toWatchMovies -> {
                navController.navigate(R.id.toWatchmoviesFragment)
                true
            }
            R.id.upcomingMovies -> {
                navController.navigate(R.id.upcomingMoviesFragment)
                true
            }
            R.id.watchedMovies -> {
                navController.navigate(R.id.watchedMoviesFragment)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    fun caricaWatchlist(onResult: (List<Pair<String, Film>>) -> Unit) {
        val uid = Firebase.auth.currentUser?.uid ?: return
        val db = Firebase.firestore
        db.collection("utenti")
            .document(uid)
            .collection("watchlist")
            .get()
            .addOnSuccessListener { result ->
                val lista = result.map { doc ->
                    val film = doc.toObject(Film::class.java)
                    Pair(doc.id, film)
                }
                onResult(lista)
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Errore nel caricamento", e)
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment)
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Notifica visione film"
            val descriptionText = "Avvisa quando il film deve essere visto/esce al cinema"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val mChannel = NotificationChannel(CHANNEL_ID, name, importance)
            mChannel.description = descriptionText
            val notificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(mChannel)
        }
    }

}