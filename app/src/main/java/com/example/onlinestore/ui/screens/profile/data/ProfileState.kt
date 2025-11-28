package com.example.onlinestore.ui.screens.profile.data

import com.example.onlinestore.domain.models.User
import com.example.onlinestore.ui.mvi.BaseState

data class ProfileState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isUpdating: Boolean = false,
    val error: String? = null
) : BaseState {

    override fun getErrorMessage(): String? = error

    // Computed properties с безопасным доступом
    val displayName: String
        get() = user?.let {
            "${it.firstName} ${it.lastName}".trim()
        } ?: "Загрузка..."

    val displayEmail: String
        get() = user?.email ?: ""

    val displayPhone: String
        get() = user?.phone ?: "Не указан"

    val firstName: String
        get() = user?.firstName ?: ""

    val lastName: String
        get() = user?.lastName ?: ""

    val userPhone: String
        get() = user?.phone ?: ""

    val isUserLoaded: Boolean
        get() = user != null
}