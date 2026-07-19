package com.example.smartnotes.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartnotes.data.firebase.AuthRepository
import com.example.smartnotes.ui.auth.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {
    private val _loginState = MutableStateFlow(AuthState())
    val loginState: StateFlow<AuthState> = _loginState

    private val _registerState = MutableStateFlow(AuthState())
    val registerState: StateFlow<AuthState> = _registerState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = AuthState(isLoading = true)
            try {
                repository.login(email, password)
                _loginState.value = AuthState(isSuccess = true)
            } catch (e: Exception) {
                _loginState.value = AuthState(
                    isError = true,
                    errorMessage = e.message ?: "Login failed"
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _registerState.value = AuthState(isLoading = true)
            try {
                repository.register(name, email, password)
                _registerState.value = AuthState(isSuccess = true)
            } catch (e: Exception) {
                _registerState.value = AuthState(
                    isError = true,
                    errorMessage = e.message ?: "Registration failed"
                )
            }
        }
    }
}