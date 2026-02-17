package com.example.satalignsolutions.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.satalignsolutions.R
import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.databinding.FragmentSatelliteSelectionBinding
import com.example.satalignsolutions.ui.adapter.SatelliteAdapter
import com.example.satalignsolutions.ui.viewmodel.SatelliteSelectionViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Fragment for selecting a satellite from the list
 */
@AndroidEntryPoint
class SatelliteSelectionFragment : Fragment() {

    private var _binding: FragmentSatelliteSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SatelliteSelectionViewModel by viewModels()

    private lateinit var satelliteAdapter: SatelliteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSatelliteSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupClickListeners()
        collectUiState()
    }

    private fun setupRecyclerView() {
        satelliteAdapter = SatelliteAdapter(
            onSatelliteClick = { satellite ->
                onSatelliteSelected(satellite)
            },
            onFavoriteClick = { satellite ->
                viewModel.toggleFavorite(satellite.id)
            }
        )

        binding.satelliteRecycler.apply {
            adapter = satelliteAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.searchEditText.addTextChangedListener { text ->
            viewModel.searchSatellites(text?.toString() ?: "")
        }
    }

    private fun setupClickListeners() {
        binding.cancelButton.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.confirmButton.setOnClickListener {
            // Navigate back to main
            findNavController().navigate(R.id.action_satellite_selection_to_main)
        }
    }

    private fun collectUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUi(state)
                }
            }
        }
    }

    private fun updateUi(state: com.example.satalignsolutions.ui.viewmodel.SatelliteSelectionUiState) {
        binding.apply {
            // Update empty state
            satelliteRecycler.isVisible = state.filteredSatellites.isNotEmpty()

            // Update recycler view
            satelliteAdapter.submitList(state.filteredSatellites)

            // Show error
            state.error?.let { error ->
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun onSatelliteSelected(satellite: Satellite) {
        viewModel.selectSatellite(satellite)
        Snackbar.make(binding.root, "Satellite sélectionné: ${satellite.name}", Snackbar.LENGTH_SHORT).show()

        // Navigate back to main fragment
        findNavController().navigate(R.id.action_satellite_selection_to_main)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
