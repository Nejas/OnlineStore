package com.example.onlinestore.ui.screens.cart.data

import com.example.onlinestore.domain.models.CartItem

data class CartState(
    val isLoading: Boolean = false,
    val cartItems: List<CartItem> = emptyList(),
    val totalAmount: Double = 0.0,
    val itemsCount: Int = 0,
    val error: String? = null
)
