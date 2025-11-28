package com.example.onlinestore.ui.screens.profile.edit.viewmodel


import com.example.onlinestore.ui.mvi.BaseIntent

sealed class EditProfileIntent : BaseIntent {
    object LoadUserProfile : EditProfileIntent()
    data class UpdateField(
        val firstName: String = "",
        val lastName: String = "",
        val phone: String = ""
    ) : EditProfileIntent()
    object SaveProfile : EditProfileIntent()
    object Cancel : EditProfileIntent()
}