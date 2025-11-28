package com.example.onlinestore.ui.screens.profile.edit.viewmodel

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class EditProfileEffect : BaseEffect {
    object NavigateBack : EditProfileEffect()
    object ShowChangesSaved : EditProfileEffect()
    data class ShowError(val message: String) : EditProfileEffect()
    object ShowCancelConfirmation : EditProfileEffect()
    object ShowValidationError : EditProfileEffect()
}