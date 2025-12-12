package com.example.onlinestore.ui.screens.favorites.data

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class FavoritesIntent : BaseIntent {
    object LoadFavorites : FavoritesIntent()
    data class ToggleFavorite(val productId: String) : FavoritesIntent()
    data class ProductClicked(val productId: String) : FavoritesIntent()
    object Retry : FavoritesIntent()
}