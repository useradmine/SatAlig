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
import com.example.satalignsolutions.databinding.FragmentLoginBinding
import com.example.satalignsolutions.service.SoundManager
import com.example.satalignsolutions.ui.viewmodel.AuthUiState
import com.example.satalignsolutions.ui.viewmodel.AuthViewModel
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModels()

    @Inject
    lateinit var soundManager: SoundManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        collectUiState()
    }

    private fun setupClickListeners() {
        binding.loginButton.setOnClickListener {
            soundManager.playClickSound()
            val email = binding.emailEditText.text.toString().trim()
            val password = binding.passwordEditText.text.toString()
            viewModel.login(email, password)
        }

        binding.registerLink.setOnClickListener {
            soundManager.playClickSound()
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    private fun collectUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    handleUiState(state)
                }
            }
        }
    }

    private fun handleUiState(state: AuthUiState) {
        when (state) {
            is AuthUiState.Idle -> {
                showLoading(false)
            }
            is AuthUiState.Loading -> {
                showLoading(true)
            }
            is AuthUiState.Success -> {
                showLoading(false)
                soundManager.playSuccessSound()
                Snackbar.make(binding.root, "Bienvenue ${state.userName}!", Snackbar.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_login_to_main)
                viewModel.resetState()
            }
            is AuthUiState.Error -> {
                showLoading(false)
                soundManager.playErrorSound()
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                viewModel.resetState()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressIndicator.isVisible = show
        binding.loginButton.isEnabled = !show
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
