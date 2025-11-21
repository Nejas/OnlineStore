// domain/repository/ICartRepository.kt
package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.CartItem
import kotlinx.coroutines.flow.Flow
import kotlin.Result

interface ICartRepository {
    suspend fun getCartItems(): Result<List<CartItem>>
    suspend fun addToCart(productId: String, variantId: String?, quantity: Int): Result<CartItem>
    suspend fun updateCartItem(cartItemId: String, quantity: Int): Result<CartItem>
    suspend fun removeFromCart(cartItemId: String): Result<Boolean>
    suspend fun clearCart(): Result<Boolean>
    suspend fun getCartTotal(): Result<Double>
    suspend fun getCartItemsCount(): Result<Int>
    suspend fun syncCartWithServer(): Result<Boolean>

    // Flow методы для реактивного UI
    fun observeCartItems(): Flow<List<CartItem>>
    fun observeCartTotal(): Flow<Double>
    fun observeCartItemsCount(): Flow<Int>
}