package com.example.onlinestore.ui.screens.profile.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.usecases.user.ProfileUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.profile.data.ProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val profileUseCases: ProfileUseCases
) : BaseViewModel<ProfileIntent, ProfileState, ProfileEffect>() {

    init {
        loadUserProfile()
    }

    private var currentUserId: String = ""

    override fun createInitialState(): ProfileState = ProfileState()

    fun setUserId(userId: String) {
        currentUserId = userId
    }

    override fun handleIntent(intent: ProfileIntent) {
        when (intent) {
            is ProfileIntent.LoadUserProfile -> loadUserProfile()
            is ProfileIntent.Logout -> logout()
            is ProfileIntent.Refresh -> refreshProfile()
            is ProfileIntent.UpdateUserProfile -> updateProfile(
                intent.firstName,
                intent.lastName,
                intent.phone
            )
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            val userId = userPreferences.getUserId()
            if (userId == null) {
                setEffect { ProfileEffect.ShowError("Пользователь не авторизован") }
                return@launch
            }

            currentUserId = userId

            println("🟡 ProfileViewModel: Loading user profile for ID: $userId")
            setState { copy(isLoading = true, error = null) }

            when (val result = profileUseCases.getUserProfile(userId)) {
                is Resource.Success -> {
                    println("🟢 ProfileViewModel: User loaded successfully: ${result.data}")
                    setState {
                        copy(
                            user = result.data,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                is Resource.Error -> {
                    println("🔴 ProfileViewModel: Error loading user: ${result.message}")
                    setState {
                        copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    setEffect {
                        ProfileEffect.ShowError(result.message ?: "Ошибка загрузки профиля")
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun refreshProfile() {
        if (currentUserId.isEmpty()) return

        viewModelScope.launch {
            setState { copy(isRefreshing = true, error = null) }

            when (val result = profileUseCases.getUserProfile(currentUserId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            user = result.data,
                            isRefreshing = false
                        )
                    }
                }
                is Resource.Error -> {
                    setState {
                        copy(
                            isRefreshing = false,
                            error = result.message
                        )
                    }
                    setEffect {
                        ProfileEffect.ShowError(result.message ?: "Ошибка обновления профиля")
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun updateProfile(firstName: String, lastName: String, phone: String?) {
        if (currentUserId.isEmpty()) return

        viewModelScope.launch {
            setState { copy(isUpdating = true, error = null) }

            when (val result = profileUseCases.updateUserProfile(currentUserId, firstName, lastName, phone)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            user = result.data,
                            isUpdating = false
                        )
                    }
                    setEffect { ProfileEffect.ShowMessage("Профиль успешно обновлен") }
                }
                is Resource.Error -> {
                    setState {
                        copy(
                            isUpdating = false,
                            error = result.message
                        )
                    }
                    setEffect {
                        ProfileEffect.ShowError(result.message ?: "Ошибка обновления профиля")
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            setEffect { ProfileEffect.ShowLogoutConfirmation }

            when (val result = profileUseCases.logout()) {
                is Resource.Success -> {
                    setEffect { ProfileEffect.NavigateToLogin }
                }
                is Resource.Error -> {
                    setEffect { ProfileEffect.ShowError("Ошибка при выходе") }
                }
                is Resource.Loading -> Unit
            }
        }
    }
}