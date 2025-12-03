package com.example.onlinestore.ui.screens.cart.data

import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.ui.mvi.BaseState
sealed class CartState : BaseState {
    data object Loading : CartState()

    data class Content(
        val items: List<CartItem> = emptyList(),
        val totalPrice: Double = 0.0,
        val totalItems: Int = 0,
        val cartErrorMessage: String? = null
    ) : CartState() {
        override fun getErrorMessage(): String? = cartErrorMessage

        val isEmpty: Boolean get() = items.isEmpty()
    }

    data object Empty : CartState()

    data class Error(val message: String) : CartState() {
    }
}