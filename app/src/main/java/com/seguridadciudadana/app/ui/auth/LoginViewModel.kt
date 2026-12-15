package com.seguridadciudadana.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seguridadciudadana.app.domain.model.User
import com.seguridadciudadana.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val registering: Boolean = false,
    val name: String = "",
    val confirmation: String = "",
    val email: String = "",
    val password: String = "",
    val termsAccepted: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedUser: User? = null
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.update { it.copy(loggedUser = user) }
            }
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onTermsAcceptedChange(accepted: Boolean) {
        _uiState.update { it.copy(termsAccepted = accepted, error = null) }
    }

    fun selectPreset(email: String, pass: String) {
        _uiState.update {
            it.copy(email = email, password = pass, termsAccepted = true, error = null)
        }
    }

    fun toggleRegistration() {
        _uiState.update { LoginUiState(email = it.email, registering = !it.registering) }
    }
    fun onNameChange(value: String) { _uiState.update { it.copy(name = value, error = null) } }
    fun onConfirmationChange(value: String) { _uiState.update { it.copy(confirmation = value, error = null) } }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.registering && (state.name.isBlank() || state.password != state.confirmation)) {
            _uiState.update { it.copy(error = "Escribe tu nombre y confirma que las contraseñas coincidan.") }
            return
        }
        if (state.email.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(error = "Ingresa tu correo y contraseña.") }
            return
        }
        if (!state.termsAccepted) {
            _uiState.update { it.copy(error = "Debes aceptar las Normas y Políticas de Privacidad para continuar.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val registration = if (state.registering) authRepository.registerUser(
                state.name, state.email, state.password, com.seguridadciudadana.app.domain.model.UserRole.CITIZEN
            ) else null
            val result = if (registration?.isFailure == true) registration else
                authRepository.login(state.email, state.password, state.termsAccepted)
            result.onSuccess { user ->
                _uiState.update { it.copy(isLoading = false, loggedUser = user, password = "", confirmation = "") }
            }.onFailure { ex ->
                _uiState.update { it.copy(isLoading = false, error = ex.message ?: "Error al iniciar sesión") }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = LoginUiState()
        }
    }
}
