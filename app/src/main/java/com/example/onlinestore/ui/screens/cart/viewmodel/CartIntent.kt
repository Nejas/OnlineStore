package com.example.onlinestore.ui.screens.cart.viewmodel
import com.example.onlinestore.ui.mvi.BaseIntent

sealed class CartIntent : BaseIntent {
    // Загрузка данных
    data object LoadCart : CartIntent()

    // Операции с товарами
    data class AddToCart(
        val productId: String,
        val variantId: String? = null,
        val quantity: Int = 1
    ) : CartIntent()

    data class UpdateQuantity(
        val cartItemId: String,
        val quantity: Int
    ) : CartIntent()

    data class RemoveItem(val cartItemId: String) : CartIntent()
    data object ClearCart : CartIntent()

    // Изменение количества
    data class IncrementQuantity(val cartItemId: String) : CartIntent()
    data class DecrementQuantity(val cartItemId: String) : CartIntent()

    // Навигация
    data object NavigateToCheckout : CartIntent()
    data object NavigateBack : CartIntent()
}