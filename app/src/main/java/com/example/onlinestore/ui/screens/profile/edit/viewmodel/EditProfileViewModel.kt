package com.example.onlinestore.ui.screens.profile.edit.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.usecases.user.ProfileUseCases
import com.example.onlinestore.ui.mvi.BaseViewModel
import com.example.onlinestore.ui.screens.profile.edit.data.EditProfileEffect
import com.example.onlinestore.ui.screens.profile.edit.data.EditProfileIntent
import com.example.onlinestore.ui.screens.profile.edit.data.EditProfileState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val profileUseCases: ProfileUseCases  // Используем UseCases вместо Repository
) : BaseViewModel<EditProfileIntent, EditProfileState, EditProfileEffect>() {

    private var currentUserId: String = ""

    override fun createInitialState(): EditProfileState = EditProfileState()

    fun setUserId(userId: String) {
        currentUserId = userId
    }

    override fun handleIntent(intent: EditProfileIntent) {
        when (intent) {
            is EditProfileIntent.LoadUserProfile -> loadUserProfile()
            is EditProfileIntent.UpdateField -> updateFields(intent)
            is EditProfileIntent.SaveProfile -> saveProfile()
            is EditProfileIntent.Cancel -> cancel()
        }
    }

    private fun loadUserProfile() {
        if (currentUserId.isEmpty()) return

        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }

            when (val result = profileUseCases.getUserProfile(currentUserId)) {
                is Resource.Success -> {
                    val user = result.data
                    if (user != null) {
                        setState {
                            copy(
                                firstName = user.firstName,
                                lastName = user.lastName,
                                phone = user.phone ?: "",
                                email =  user.email,
                                originalFirstName = user.firstName,
                                originalLastName = user.lastName,
                                originalPhone = user.phone ?: "",
                                originalEmail = user.email,
                                isLoading = false
                            )
                        }
                    } else {
                        setState {
                            copy(
                                isLoading = false,
                                error = "Данные пользователя не найдены"
                            )
                        }
                        setEffect {
                            EditProfileEffect.ShowError("Данные пользователя не найдены")
                        }
                    }
                }
                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                    setEffect {
                        EditProfileEffect.ShowError(result.message ?: "Ошибка загрузки профиля")
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun updateFields(intent: EditProfileIntent.UpdateField) {
        setState {
            copy(
                firstName = intent.firstName.ifEmpty { state.value.firstName },
                lastName = intent.lastName.ifEmpty { state.value.lastName },
                phone = intent.phone.ifEmpty { state.value.phone }
            )
        }
    }

    private fun saveProfile() {
        if (currentUserId.isEmpty()) return

        // Валидация
        if (!state.value.isValid) {
            setEffect { EditProfileEffect.ShowValidationError }
            return
        }

        viewModelScope.launch {
            setState { copy(isSaving = true, error = null) }

            when (val result = profileUseCases.updateUserProfile(
                userId = currentUserId,
                firstName = state.value.firstName,
                lastName = state.value.lastName,
                phone = state.value.phone.ifEmpty { null }
            )) {
                is Resource.Success -> {
                    setState { copy(isSaving = false) }
                    setEffect {
                        EditProfileEffect.ShowChangesSaved
                        EditProfileEffect.NavigateBack
                    }
                }
                is Resource.Error -> {
                    setState {
                        copy(
                            isSaving = false,
                            error = result.message
                        )
                    }
                    setEffect {
                        EditProfileEffect.ShowError(result.message ?: "Ошибка сохранения")
                    }
                }
                is Resource.Loading -> Unit
            }
        }
    }

    private fun cancel() {
        if (state.value.hasChanges) {
            setEffect { EditProfileEffect.ShowCancelConfirmation }
        } else {
            setEffect { EditProfileEffect.NavigateBack }
        }
    }
}