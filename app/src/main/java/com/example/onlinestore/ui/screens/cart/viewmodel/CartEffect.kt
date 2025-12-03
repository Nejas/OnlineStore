package com.example.onlinestore.ui.screens.cart.viewmodel
import com.example.onlinestore.ui.mvi.BaseEffect

sealed class CartEffect : BaseEffect {
    // Навигация
    data object NavigateToCheckout : CartEffect()
    data object NavigateBack : CartEffect()

    // Сообщения
    data class ShowMessage(val message: String) : CartEffect()
    data class ShowError(val message: String) : CartEffect()
}