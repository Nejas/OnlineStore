package com.example.onlinestore.domain.models

data class CartItem(
    val id: String,
    val productId: String,
    val productName: String,
    val productImage: String,
    val variantId: String?,
    val size: String?,
    val color: String?,
    val price: Double,
    val quantity: Int
) {
    val totalPrice: Double
        get() = price * quantity
}