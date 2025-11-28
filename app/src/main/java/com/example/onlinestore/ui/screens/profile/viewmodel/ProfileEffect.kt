package com.example.onlinestore.ui.screens.profile.viewmodel


import com.example.onlinestore.ui.mvi.BaseEffect

sealed class ProfileEffect : BaseEffect {
    // Навигационные эффекты
    object NavigateToLogin : ProfileEffect()

    // UI эффекты
    data class ShowError(val message: String) : ProfileEffect()
    data class ShowMessage(val message: String) : ProfileEffect()
    object ShowLogoutConfirmation : ProfileEffect()
}