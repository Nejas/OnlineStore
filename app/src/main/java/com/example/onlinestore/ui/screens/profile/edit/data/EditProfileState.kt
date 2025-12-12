package com.example.onlinestore.ui.screens.profile.edit.data

import com.example.onlinestore.ui.mvi.BaseState

data class EditProfileState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email:String = "",
    val originalFirstName: String = "",
    val originalLastName: String = "",
    val originalPhone: String = "",
    val originalEmail:String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null
) : BaseState {

    override fun getErrorMessage(): String? = error
    fun getProfileMenu(): List<String>{
        return listOf(originalFirstName,originalFirstName,originalPhone,)
    }
    val hasChanges: Boolean
        get() = firstName != originalFirstName ||
                lastName != originalLastName ||
                phone != originalPhone

    val isValid: Boolean
        get() = firstName.isNotBlank() && lastName.isNotBlank()
}