package com.example.onlinestore.ui.screens.favorites.data

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class FavoritesEffect : BaseEffect {
    data class ShowMessage(val message: String) : FavoritesEffect()
    data class ShowError(val message: String) : FavoritesEffect()
    data class NavigateToProductDetail(val productId: String) : FavoritesEffect()
}