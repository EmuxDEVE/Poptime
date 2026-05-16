package com.example.memall2

import android.annotation.SuppressLint
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.memall2.viewmodel.RecommendationViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.material.card.MaterialCardView

class RecommendationFragment : Fragment() {

    private val viewModel: RecommendationViewModel by activityViewModels()
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    //registra il launcher per la richiesta dei permessi.
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            //se l'utente concede il permesso, prova a ottenere la posizione
            getCurrentLocationAndRecommend()
        } else {
            //se nega, mostra un messaggio
            Toast.makeText(requireContext(), "Permesso di localizzazione negato.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.recommendation_fragment, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //meteo Inizializza il client per la posizione qui
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())


        //freccia indietro e titolo toolbar
        (requireActivity() as AppCompatActivity).supportActionBar?.setDisplayHomeAsUpEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Scegli il film adatto"

        val cardByMood: MaterialCardView = view.findViewById(R.id.card_by_mood)
        val cardBySituation: MaterialCardView = view.findViewById(R.id.card_by_situation)

        cardByMood.setOnClickListener {
            //naviga al SelectionFragment passando "mood" come argomento
            val bundle = bundleOf("selectionType" to "mood")
            findNavController().navigate(R.id.action_recommendationFragment_to_selectionFragment, bundle)
        }

        cardBySituation.setOnClickListener {
            //naviga al SelectionFragment passando "situation" come argomento
            val bundle = bundleOf("selectionType" to "situation")
            findNavController().navigate(R.id.action_recommendationFragment_to_selectionFragment, bundle)
        }

        val cardByWeather: MaterialCardView = view.findViewById(R.id.card_by_weather)
        cardByWeather.setOnClickListener {
            handleWeatherRecommendationClick()
        }
    }
    private fun handleWeatherRecommendationClick() {
        when {
            //controlla se il permesso è già stato concesso
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                //se sì, procede a ottenere la posizione
                getCurrentLocationAndRecommend()
            }

            else -> {
                //lancia la richiesta di permesso
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
    }

    @SuppressLint("MissingPermission") //usato questo avviso perché il permesso è già stato controllato nel blocco when
    private fun getCurrentLocationAndRecommend() {
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val lat = location.latitude
                    val lon = location.longitude

                    //chiama la nuova funzione del ViewModel
                    viewModel.ottieniConsigliPerMeteo(lat, lon)

                    //naviga direttamente alla schermata dei risultati
                    findNavController().navigate(R.id.action_recommendationFragment_to_resultsFragment)

                } else {
                    Toast.makeText(requireContext(), "Impossibile ottenere la posizione. Assicurati che il GPS sia attivo.", Toast.LENGTH_LONG).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Errore durante il recupero della posizione.", Toast.LENGTH_SHORT).show()
            }
    }


}