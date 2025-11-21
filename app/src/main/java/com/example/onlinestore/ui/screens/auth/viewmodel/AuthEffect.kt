package com.example.onlinestore.ui.screens.auth.viewmodel

sealed class AuthEffect {
    object NavigationMain : AuthEffect()
    object ShowRegistrationSuccess : AuthEffect()
}