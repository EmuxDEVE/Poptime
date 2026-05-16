package com.example.memall2



import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.memall2.adapter.MovieAdapter
import com.example.memall2.viewmodel.RecommendationViewModel


//mostra i risultati dei film consigliati
class ResultsFragment : Fragment(R.layout.results_fragment) {

    private lateinit var viewModel: RecommendationViewModel
    private lateinit var movieAdapter: MovieAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Scegli il film adatto"
        viewModel = ViewModelProvider(requireActivity()).get(RecommendationViewModel::class.java)
        val recyclerView: RecyclerView = view.findViewById(R.id.rv_results)

        movieAdapter = MovieAdapter { film ->
            val action = ResultsFragmentDirections
                .actionResultsFragmentToMovieDetailFragment(film.id)
            findNavController().navigate(action)
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = movieAdapter

//mettiti in ascolto dei risultati e degli errori
        observeViewModel()
    }

    private fun observeViewModel() {
        val recyclerView: RecyclerView = requireView().findViewById(R.id.rv_results)
        val emptyTextView: TextView = requireView().findViewById(R.id.tv_empty)
        //mostra la lista dei film consigliati (filtrati "Da Vedere") o messaggio vuoto
        viewModel.raccomandazioni.observe(viewLifecycleOwner) { filmList ->
            val daVedere = filmList.filter { it.stato.equals("Da Vedere", ignoreCase = true) }

            if (daVedere.isNotEmpty()) {
                recyclerView.visibility = View.VISIBLE
                emptyTextView.visibility = View.GONE
                movieAdapter.submitListWithCustomOrder(daVedere)
            } else {
                recyclerView.visibility = View.GONE
                emptyTextView.visibility = View.VISIBLE
            }
        }


//eventuali errori
        viewModel.erroreEvent.observe(viewLifecycleOwner) { errore ->
            errore?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.onErrorShown()
            }

        }

    }

}