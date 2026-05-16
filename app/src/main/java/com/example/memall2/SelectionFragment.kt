package com.example.memall2

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.RecyclerView
import com.example.memall2.adapter.SelectionAdapter
import com.example.memall2.adapter.SelectionItem
import com.example.memall2.mapping.RecommendationMapper
import com.example.memall2.viewmodel.RecommendationViewModel
//fragment che mostra le opzioni di selezione (mood o situazione)
class SelectionFragment : Fragment(R.layout.selection_fragment) {

    private val args: SelectionFragmentArgs by navArgs()
    private lateinit var viewModel: RecommendationViewModel

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = ViewModelProvider(requireActivity())[RecommendationViewModel::class.java]

        val selectionType = args.selectionType //può essere "mood" o "situation"

        val titleTextView: TextView = view.findViewById(R.id.selection_title)
        val recyclerView: RecyclerView = view.findViewById(R.id.rv_selection)

        if (selectionType == "mood") {
            titleTextView.text = "Qual è il tuo mood?"
            val moodItems = RecommendationMapper.availableMoods.map {
                SelectionItem(it, getIconForMood(it))
            }
            recyclerView.adapter = SelectionAdapter(moodItems) { selectedItem ->
                viewModel.clearResults()
                viewModel.ottieniConsigliPerMood(selectedItem.name)
                findNavController().navigate(R.id.action_selectionFragment_to_resultsFragment)
            }
        } else {
            titleTextView.text = "Con chi sei attualmente?"
            val situationItems = RecommendationMapper.availableSituations.map {
                SelectionItem(it, getIconForSituation(it))
            }
            recyclerView.adapter = SelectionAdapter(situationItems) { selectedItem ->
                viewModel.clearResults()
                viewModel.ottieniConsigliPerSituazione(selectedItem.name)
                findNavController().navigate(R.id.action_selectionFragment_to_resultsFragment)
            }
        }
    }
    //mappa mood → icona
    private fun getIconForMood(mood: String): Int {
        return when (mood) {
            "Divertente/Leggero" -> R.drawable.ic_mood_happy
            "Triste/Commovente" -> R.drawable.ic_mood_sad
            "Teso/Spaventoso" -> R.drawable.ic_teso
            "Romantico" -> R.drawable.ic_mood_romance
            "Riflessivo" -> R.drawable.ic_mood_riflessivo
            "Avventuroso/Adrenalinico" -> R.drawable.ic_mood_avventura
            else -> R.drawable.ic_mood_funny
        }
    }
   //mappa situazione → icona
    private fun getIconForSituation(situation: String): Int {
        return when (situation) {
            "Da solo" -> R.drawable.ic_da_solo
            "Con amici" -> R.drawable.ic_amici
            "Con il partner" -> R.drawable.ic_coppia
            "Con la famiglia" -> R.drawable.ic_famiglia
            else -> R.drawable.avventura
        }
    }
}
