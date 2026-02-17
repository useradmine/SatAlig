package com.example.satalignsolutions.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.satalignsolutions.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Veuillez remplir tous les champs")
            return
        }

        _uiState.value = AuthUiState.Loading

        viewModelScope.launch {
            authRepository.login(email, password)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user.name)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Échec de connexion")
                }
        }
    }

    fun register(email: String, password: String, name: String) {
        if (email.isBlank() || password.isBlank() || name.isBlank()) {
            _uiState.value = AuthUiState.Error("Veuillez remplir tous les champs")
            return
        }

        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Le mot de passe doit contenir au moins 6 caractères")
            return
        }

        _uiState.value = AuthUiState.Loading

        viewModelScope.launch {
            authRepository.register(email, password, name)
                .onSuccess { user ->
                    _uiState.value = AuthUiState.Success(user.name)
                }
                .onFailure { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Échec d'inscription")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun checkAuthStatus() {
        viewModelScope.launch {
            val isAuth = authRepository.isUserAuthenticated()
            if (isAuth) {
                authRepository.getCurrentUser().collect { user ->
                    user?.let {
                        _uiState.value = AuthUiState.Success(it.name)
                    }
                }
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val userName: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
