package com.example.onlinestore.ui.screens.cart.viewmodel

sealed class CartIntent {
    object LoadCartItems : CartIntent()
    data class AddToCart(val productId: String, val variantId: String? = null, val quantity: Int = 1) : CartIntent()
    data class UpdateQuantity(val cartItemId: String, val quantity: Int) : CartIntent()
    data class RemoveFromCart(val cartItemId: String) : CartIntent()
    object ClearCart : CartIntent()
}