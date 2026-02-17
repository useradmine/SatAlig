package com.example.satalignsolutions.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.satalignsolutions.R
import com.example.satalignsolutions.data.model.Satellite
import com.example.satalignsolutions.databinding.FragmentMainBinding
import com.example.satalignsolutions.service.SoundManager
import com.example.satalignsolutions.ui.viewmodel.AlignmentStatus
import com.example.satalignsolutions.ui.viewmodel.MainViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main fragment - Satellite alignment screen
 * Displays compass, elevation, signal quality and alignment assistance
 */
@AndroidEntryPoint
class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MainViewModel by viewModels()

    @Inject
    lateinit var soundManager: SoundManager

    private var lastAlignmentStatus: AlignmentStatus = AlignmentStatus.IDLE

    // Permission request launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                // Permission granted, start location updates
                viewModel.startLocationUpdates()
            }
            else -> {
                // Permission denied
                Snackbar.make(
                    binding.root,
                    "Permission de localisation requise pour l'alignement",
                    Snackbar.LENGTH_LONG
                ).show()
                soundManager.playErrorSound()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupMenu()
        setupClickListeners()
        checkLocationPermission()
        collectUiState()
    }

    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_main, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_logout -> {
                        soundManager.playClickSound()
                        showLogoutConfirmation()
                        true
                    }
                    R.id.action_settings -> {
                        soundManager.playClickSound()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    private fun setupClickListeners() {
        binding.apply {
            // Find Satellite button - opens selection dialog
            btnFindSatellite.setOnClickListener {
                soundManager.playClickSound()
                findNavController().navigate(R.id.action_main_to_satellite_selection)
            }

            // History button
            historyButton.setOnClickListener {
                soundManager.playClickSound()
                findNavController().navigate(R.id.action_main_to_history)
            }

            // Save alignment button
            saveButton.setOnClickListener {
                soundManager.playClickSound()
                viewModel.saveCurrentAlignment()
            }

            // FAB for quick satellite change
            fabSatellite.setOnClickListener {
                soundManager.playClickSound()
                findNavController().navigate(R.id.action_main_to_satellite_selection)
            }

            // Manual adjustment button
            btnManual.setOnClickListener {
                soundManager.playClickSound()
                showManualAdjustmentDialog()
            }

            // Settings button
            settingsButton.setOnClickListener {
                soundManager.playClickSound()
            }

            // Favorite button
            btnFavorite.setOnClickListener {
                soundManager.playClickSound()
            }
        }
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission already granted
                viewModel.startLocationUpdates()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> {
                // Show rationale dialog
                soundManager.playNotificationSound()
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Permission de localisation")
                    .setMessage("Cette application a besoin d'accéder à votre position pour calculer l'orientation vers le satellite.")
                    .setPositiveButton("Autoriser") { _, _ ->
                        requestLocationPermission()
                    }
                    .setNegativeButton("Refuser", null)
                    .show()
            }
            else -> {
                // Request permission
                requestLocationPermission()
            }
        }
    }

    private fun requestLocationPermission() {
        locationPermissionRequest.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ))
    }

    private fun collectUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    updateUi(state)
                    handleAlignmentSounds(state)
                }
            }
        }
    }

    private fun updateUi(state: com.example.satalignsolutions.ui.viewmodel.MainUiState) {
        binding.apply {
            // Update satellite info
            state.selectedSatelliteName?.let { name ->
                tvSelectedSatellite.text = name
                tvSelectedSatellite.isVisible = true
            } ?: run {
                tvSelectedSatellite.text = getString(R.string.select_satellite)
                tvSelectedSatellite.isVisible = true
            }

            // Update location info
            if (state.currentLatitude != null && state.currentLongitude != null) {
                tvLocation.text = String.format(
                    "Position: %.4f°, %.4f°",
                    state.currentLatitude,
                    state.currentLongitude
                )
                tvLocation.isVisible = true
            }

            // Update target angles
            state.targetParameters?.let { params ->
                tvTargetAzimuth.text = "Cible Azimut: ${String.format("%.1f°", params.azimuth)}"
                tvTargetElevation.text = "Cible Élévation: ${String.format("%.1f°", params.elevation)}"
                tvLnbSkew.text = "Skew LNB: ${String.format("%.1f°", params.lnbSkew)}"

                tvTargetAzimuth.isVisible = true
                tvTargetElevation.isVisible = true
                tvLnbSkew.isVisible = true
            }

            // Update current sensor readings
            tvCurrentAzimuth.text = "Azimut actuel: ${String.format("%.1f°", state.currentAzimuth)}"
            tvCurrentElevation.text = "Élévation actuelle: ${String.format("%.1f°", state.currentElevation)}"

            // Update signal quality
            progressSignalQuality.progress = state.signalQuality
            tvSignalQuality.text = "${state.signalQuality}%"

            // Update signal quality bar color based on status
            val qualityColor = when (state.alignmentStatus) {
                AlignmentStatus.ALIGNED -> android.R.color.holo_green_dark
                AlignmentStatus.CLOSE -> android.R.color.holo_orange_light
                AlignmentStatus.FAR -> android.R.color.holo_red_dark
                AlignmentStatus.IDLE -> android.R.color.darker_gray
            }
            progressSignalQuality.progressTintList = ContextCompat.getColorStateList(requireContext(), qualityColor)

            // Update alignment status text and indicator
            tvAlignmentStatus.text = viewModel.getAlignmentHint()
            val statusColor = when (state.alignmentStatus) {
                AlignmentStatus.ALIGNED -> android.R.color.holo_green_dark
                AlignmentStatus.CLOSE -> android.R.color.holo_orange_light
                AlignmentStatus.FAR -> android.R.color.holo_red_dark
                AlignmentStatus.IDLE -> android.R.color.darker_gray
            }
            tvAlignmentStatus.setTextColor(ContextCompat.getColor(requireContext(), statusColor))

            // Show/hide aligned indicator
            ivAlignedIndicator.isVisible = state.alignmentStatus == AlignmentStatus.ALIGNED

            // Loading state
            progressLocationLoading.isVisible = state.isLoadingLocation

            // Show success message
            if (state.saveSuccess) {
                soundManager.playSuccessSound()
                Snackbar.make(binding.root, "Alignement sauvegardé!", Snackbar.LENGTH_SHORT).show()
                viewModel.clearSaveSuccess()
            }

            // Show error
            state.error?.let { error ->
                soundManager.playErrorSound()
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
    }

    /**
     * Handle alignment status changes and play appropriate sounds
     */
    private fun handleAlignmentSounds(state: com.example.satalignsolutions.ui.viewmodel.MainUiState) {
        // Only play sound when status changes
        if (state.alignmentStatus != lastAlignmentStatus) {
            when (state.alignmentStatus) {
                AlignmentStatus.ALIGNED -> soundManager.playAlignmentSuccessSound()
                AlignmentStatus.CLOSE -> soundManager.playAlignmentCloseSound()
                AlignmentStatus.FAR -> soundManager.playAlignmentFarSound()
                AlignmentStatus.IDLE -> { /* No sound for idle */ }
            }
            lastAlignmentStatus = state.alignmentStatus
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Déconnexion")
            .setMessage("Êtes-vous sûr de vouloir vous déconnecter?")
            .setPositiveButton("Déconnecter") { _, _ ->
                soundManager.playSuccessSound()
                findNavController().navigate(R.id.action_main_to_login)
            }
            .setNegativeButton("Annuler") { _, _ ->
                soundManager.playClickSound()
            }
            .show()
    }

    private fun showManualAdjustmentDialog() {
        // TODO: Implement manual adjustment dialog
    }

    override fun onResume() {
        super.onResume()
        // Start sensor updates when fragment is visible
        viewModel.startSensorUpdates()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
