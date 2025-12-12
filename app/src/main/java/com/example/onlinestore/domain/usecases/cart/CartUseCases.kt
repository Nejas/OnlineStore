package com.example.onlinestore.domain.usecases.cart

import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.repository.ICartRepository
import javax.inject.Inject

class CartUseCases @Inject constructor(
    val repository: ICartRepository
) {
    suspend fun addToCartById(
        productId: String,
        variantId: String? = null,
        quantity: Int = 1
    ): Result<CartItem> {
        return repository.addToCart(productId, variantId, quantity)
    }

    suspend fun addProductToCart(
        product: Product,
        selectedVariantIndex: Int = 0,
        quantity: Int = 1
    ): Result<CartItem> {
        val variantId = if (product.variants.isNotEmpty()) {
            product.variants[selectedVariantIndex].id
        } else {
            null
        }

        return repository.addToCart(
            productId = product.id,
            variantId = variantId,
            quantity = quantity
        )
    }

    // CartUseCases.kt
    suspend fun getCartItems(): Result<List<CartItem>> {
        return try {
            // ДОБАВЬТЕ ЛОГИРОВАНИЕ
            println("DEBUG: Вызов getCartItems()")
            val result = repository.getCartItems()
            println("DEBUG: Результат getCartItems: $result")
            result
        } catch (e: Exception) {
            println("DEBUG: Ошибка в getCartItems: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun updateCartItem(cartItemId: String, quantity: Int): Result<CartItem> {
        return repository.updateCartItem(cartItemId, quantity)
    }

    suspend fun removeFromCart(cartItemId: String): Result<Boolean> {
        return repository.removeFromCart(cartItemId)
    }

    suspend fun clearCart(): Result<Boolean> {
        return repository.clearCart()
    }

    suspend fun getCartTotal(): Result<Double> {
        return repository.getCartTotal()
    }

    suspend fun getCartItemsCount(): Result<Int> {
        return repository.getCartItemsCount()
    }
}