package com.example.satalignsolutions.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.satalignsolutions.R
import com.example.satalignsolutions.databinding.FragmentSplashBinding
import com.example.satalignsolutions.ui.viewmodel.SplashDestination
import com.example.satalignsolutions.ui.viewmodel.SplashViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectNavigationEvents()
        viewModel.checkAuthAndNavigate()
    }

    private fun collectNavigationEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.navigateTo.collect { destination ->
                    when (destination) {
                        SplashDestination.LOGIN -> {
                            findNavController().navigate(R.id.action_splash_to_login)
                            viewModel.onNavigationHandled()
                        }
                        SplashDestination.MAIN -> {
                            findNavController().navigate(R.id.action_splash_to_main)
                            viewModel.onNavigationHandled()
                        }
                        null -> {} // Do nothing
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
