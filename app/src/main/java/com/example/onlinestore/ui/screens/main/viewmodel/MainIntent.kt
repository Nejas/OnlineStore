// 📁 ui/screens/main/viewmodel/MainIntent.kt
package com.example.onlinestore.ui.screens.main.viewmodel

import com.example.onlinestore.ui.mvi.BaseIntent

sealed class MainIntent : BaseIntent {
    // Загрузка данных
    object LoadInitialData : MainIntent()
    object Retry : MainIntent()

    // Поиск
    data class SearchQueryChanged(val query: String) : MainIntent()
    object SearchClicked : MainIntent()
    object ClearSearch : MainIntent()

    // Навигация
    data class ProductClicked(val productId: String) : MainIntent()
    data class CategoryClicked(val categoryId: String) : MainIntent()
    object SeeAllProductsClicked : MainIntent()
    object OpenCartClicked : MainIntent()
    object OpenProfileClicked : MainIntent()

    // Избранное
    data class ToggleFavorite(val productId: String) : MainIntent()

    // Корзина
    data class AddToCart(val productId: String, val variantId: String? = null) : MainIntent()
}