package com.example.satalignsolutions.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.satalignsolutions.R
import com.example.satalignsolutions.data.model.AlignmentData
import com.example.satalignsolutions.databinding.FragmentHistoryBinding
import com.example.satalignsolutions.ui.adapter.HistoryAdapter
import com.example.satalignsolutions.ui.viewmodel.HistoryViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * Fragment for displaying alignment history
 */
@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HistoryViewModel by viewModels()

    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupClickListeners()
        collectUiState()
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(
            onDeleteClick = { alignment ->
                showDeleteConfirmation(alignment)
            },
            onItemClick = { alignment ->
                // Show alignment details
                showAlignmentDetails(alignment)
            }
        )

        binding.historyRecycler.apply {
            adapter = historyAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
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

    private fun updateUi(state: com.example.satalignsolutions.ui.viewmodel.HistoryUiState) {
        binding.apply {
            // Update empty state
            emptyState.isVisible = state.alignments.isEmpty()
            historyRecycler.isVisible = state.alignments.isNotEmpty()

            // Update recycler view
            historyAdapter.submitList(state.alignments)

            // Update stats
            totalCount.text = state.alignments.size.toString()
            successCount.text = state.alignments.count { it.isAligned }.toString()

            // Show error
            state.error?.let { error ->
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    private fun showDeleteConfirmation(alignment: AlignmentData) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Supprimer l'alignement")
            .setMessage("Êtes-vous sûr de vouloir supprimer cet alignement pour ${alignment.satelliteName} ?")
            .setPositiveButton("Supprimer") { _, _ ->
                viewModel.deleteAlignment(alignment.id)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showAlignmentDetails(alignment: AlignmentData) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(alignment.satelliteName)
            .setMessage(buildString {
                appendLine("Date: ${java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(alignment.timestamp))}")
                appendLine("Position: ${String.format("%.4f°, %.4f°", alignment.userLatitude, alignment.userLongitude)}")
                appendLine()
                appendLine("Azimut: ${alignment.getFormattedAzimuth()}")
                appendLine("Élévation: ${alignment.getFormattedElevation()}")
                appendLine("Skew LNB: ${alignment.getFormattedSkew()}")
                appendLine()
                appendLine("Qualité du signal: ${alignment.signalQuality}%")
                append("Statut: ${if (alignment.isAligned) "Aligné" else "Non aligné"}")
            })
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
