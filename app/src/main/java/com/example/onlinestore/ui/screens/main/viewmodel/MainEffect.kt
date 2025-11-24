package com.example.onlinestore.ui.screens.main.viewmodel

import com.example.onlinestore.ui.mvi.BaseEffect

sealed class MainEffect : BaseEffect {
    // Навигация
    data class NavigateToProductDetail(val productId: String) : MainEffect()
    data class NavigateToCategory(val categoryId: String) : MainEffect()
    object NavigateToSearch : MainEffect()
    object NavigateToAllProducts : MainEffect()
    object NavigateToCart : MainEffect()
    object NavigateToProfile : MainEffect()

    // UI эффекты
    data class ShowError(val message: String) : MainEffect()
    data class ShowMessage(val message: String) : MainEffect()
    object ShowLoading : MainEffect()
    object HideLoading : MainEffect()

    // Действия
    data class AddToCartSuccess(val productName: String) : MainEffect()
    data class ToggleFavoriteSuccess(val isFavorite: Boolean) : MainEffect()

    // Внешние события
    object RequestLocationPermission : MainEffect()
    object OpenSettings : MainEffect()
}