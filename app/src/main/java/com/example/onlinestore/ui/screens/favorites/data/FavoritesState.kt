package com.example.onlinestore.ui.screens.favorites.data

import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.ui.mvi.BaseState

data class FavoritesState(
    val favorites: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
) : BaseState {
    override fun getErrorMessage(): String? = error
}