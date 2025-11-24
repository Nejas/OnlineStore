// 📁 ui/screens/home/viewmodel/HomeIntent.kt
package com.example.onlinestore.ui.screens.home.viewmodel

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class HomeIntent: BaseIntent {
    object LoadInitialData : HomeIntent()
    object Retry : HomeIntent()
    data class SearchQueryChanged(val query: String) : HomeIntent()
    data class ProductClicked(val productId: String) : HomeIntent()
    data class AddToCart(val productId: String) : HomeIntent()
    data class ToggleFavorite(val productId: String) : HomeIntent() // Оставляем для заглушки
}