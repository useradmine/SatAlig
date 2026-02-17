package com.example.satalignsolutions.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satalignsolutions.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _navigateTo = MutableStateFlow<SplashDestination?>(null)
    val navigateTo: StateFlow<SplashDestination?> = _navigateTo.asStateFlow()

    fun checkAuthAndNavigate() {
        viewModelScope.launch {
            delay(2000) // 2 seconds splash delay
            
            val isAuthenticated = authRepository.isUserAuthenticated()
            _navigateTo.value = if (isAuthenticated) {
                SplashDestination.MAIN
            } else {
                SplashDestination.LOGIN
            }
        }
    }

    fun onNavigationHandled() {
        _navigateTo.value = null
    }
}

enum class SplashDestination {
    LOGIN, MAIN
}
