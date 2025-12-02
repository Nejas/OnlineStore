package com.example.onlinestore.ui.screens.profile.viewmodel

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class ProfileIntent : BaseIntent {
    object LoadUserProfile : ProfileIntent()
    object Logout : ProfileIntent()
    object RequestLogout: ProfileIntent()
    object Refresh : ProfileIntent()
    data class UpdateUserProfile(
        val firstName: String,
        val lastName: String,
        val phone: String?
    ) : ProfileIntent()

}