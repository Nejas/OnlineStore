package com.example.onlinestore.ui.screens.auth.viewmodel

sealed class AuthIntent {
    data class Login(
        val email: String,
        val password: String
    ) : AuthIntent()

    data class Register(
        val email: String,
        val password: String,
        val firstName: String,
        val lastName: String,
        val middleName:String,
        val phone: String? = null
    ) : AuthIntent()

    data class UpdateEmail(val email: String) : AuthIntent()
    data class UpdatePassword(val password: String) : AuthIntent()
    object TogglePasswordVisibility : AuthIntent()
    object ClearError : AuthIntent()
}