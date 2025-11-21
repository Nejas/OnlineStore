// presentation/screens/auth/viewmodel/AuthViewModel.kt
package com.example.onlinestore.ui.screens.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.repository.IAuthRepository
import com.example.onlinestore.domain.usecases.auth.CheckAuthStatusUseCase
import com.example.onlinestore.domain.usecases.auth.LoginUseCase
import com.example.onlinestore.domain.usecases.auth.RegisterUseCase
import com.example.onlinestore.ui.screens.auth.data.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
    private val checkAuthStatusUseCase: CheckAuthStatusUseCase,
    private val authRepository: IAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect = _effect.asSharedFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Login -> login(intent.email, intent.password)
            is AuthIntent.Register -> register(
                intent.email,
                intent.password,
                intent.firstName,
                intent.lastName,
                intent.middleName,
                intent.phone
            )
            is AuthIntent.UpdateEmail -> updateEmail(intent.email)
            is AuthIntent.UpdatePassword -> updatePassword(intent.password)
            is AuthIntent.TogglePasswordVisibility -> togglePasswordVisibility()
            AuthIntent.ClearError -> clearError()
        }
    }

    private fun updateEmail(email: String) {
        _state.value = _state.value.copy(email = email)
    }

    private fun updatePassword(password: String) {
        _state.value = _state.value.copy(password = password)
    }

    private fun togglePasswordVisibility() {
        _state.value = _state.value.copy(
            isPasswordVisible = !_state.value.isPasswordVisible
        )
    }

    private fun login(email: String, password: String) {
        println("🟡 VIEWMODEL: === LOGIN VIEWMODEL START ===")
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                println("🟡 VIEWMODEL: Calling useCase...")
                val result = loginUseCase(email, password)
                println("🟡 VIEWMODEL: UseCase result - isSuccess: ${result.isSuccess}")

                if (result.isSuccess) {
                    val authResponse = result.getOrThrow()
                    println("🟢 VIEWMODEL: Login SUCCESS, emitting navigation effect")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )
                    _effect.emit(AuthEffect.NavigationMain)
                    println("🟢 VIEWMODEL: Navigation effect emitted")
                } else {
                    val exception = result.exceptionOrNull()
                    println("🔴 VIEWMODEL: Login failed: ${exception?.message}")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception?.message ?: "Ошибка авторизации"
                    )
                }
            } catch (e: Exception) {
                println("🔴 VIEWMODEL: Exception: ${e.message}")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Неизвестная ошибка"
                )
            }
        }
    }

    private fun register(
        email: String,
        password: String,
        firstName: String,
        lastName: String,
        middleName: String?,
        phone: String?
    ) {
        println("🟡 VIEWMODEL: === REGISTER VIEWMODEL START ===")
        println("🟡 VIEWMODEL: Data received - email: $email, name: $firstName $lastName")

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                println("🟡 VIEWMODEL: Calling register useCase...")
                val result = registerUseCase(email, password, firstName, lastName, middleName, phone)
                println("🟡 VIEWMODEL: UseCase result - isSuccess: ${result.isSuccess}")

                if (result.isSuccess) {
                    println("🟢 VIEWMODEL: Register SUCCESS, emitting navigation effect")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isLoggedIn = true
                    )
                    _effect.emit(AuthEffect.NavigationMain)
                    println("🟢 VIEWMODEL: Navigation effect emitted")
                } else {
                    val exception = result.exceptionOrNull()
                    println("🔴 VIEWMODEL: Register failed: ${exception?.message}")
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = exception?.message ?: "Ошибка регистрации"
                    )
                }
            } catch (e: Exception) {
                println("🔴 VIEWMODEL: Exception: ${e.message}")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Неизвестная ошибка"
                )
            }
        }
    }
    suspend fun checkAuthStatus(): Boolean {
        return try {
            val result = checkAuthStatusUseCase()
            if (result) {
                _state.value = _state.value.copy(isLoggedIn = true)
            }
            result
        } catch (e: Exception) {
            false
        }
    }

    fun getCurrentUser(): User? {
        return authRepository.getCurrentUser()
    }
    private fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}