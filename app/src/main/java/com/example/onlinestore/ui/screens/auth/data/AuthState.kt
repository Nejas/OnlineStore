package com.example.onlinestore.ui.screens.auth.data

data class AuthState(
    // Состояние загрузки и ошибок
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,

    // Данные формы логина
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false
) {
    // Вспомогательные свойства для валидации (опционально)
    val isLoginFormValid: Boolean
        get() = email.isNotBlank() && password.isNotBlank()

    val isEmailValid: Boolean
        get() = email.contains("@") && email.contains(".")
}