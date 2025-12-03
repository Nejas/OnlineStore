package com.example.onlinestore.data.repository

import com.example.onlinestore.data.config.AppConfig
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.requests.AddToCartRequest
import com.example.onlinestore.data.remote.models.requests.UpdateCartItemRequest
import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.repository.ICartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepository @Inject constructor(
    private val apiService: StoreApiService
) : ICartRepository {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    override fun observeCartItems(): StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _cartTotal = MutableStateFlow(0.0)
    override fun observeCartTotal(): StateFlow<Double> = _cartTotal.asStateFlow()

    private val _cartItemsCount = MutableStateFlow(0)
    override fun observeCartItemsCount(): StateFlow<Int> = _cartItemsCount.asStateFlow()

    override suspend fun getCartItems(): Result<List<CartItem>> {
        return try {
            val response = apiService.getCart()

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true && body.cart != null) {
                    val serverCartItems = body.cart.items.map {
                        it.toDomain().copy(
                            productImage = buildFullImageUrl(it.product.mainImageUrl)
                        )
                    }

                    // Update cache
                    updateCache(serverCartItems)

                    Result.success(serverCartItems)
                } else {
                    Result.failure(Exception(body?.error ?: "Неизвестная ошибка сервера"))
                }
            } else {
                Result.failure(Exception("HTTP ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка сети: ${e.message}"))
        }
    }

    override suspend fun addToCart(productId: String, variantId: String?, quantity: Int): Result<CartItem> {
        return try {
            val response = apiService.addToCart(
                AddToCartRequest(productId, variantId, quantity)
            )

            println("🔵 [CartRepository] AddToCart Response: ${response.code()}")

            if (response.isSuccessful) {
                val body = response.body()
                println("🔵 [CartRepository] Response Body: $body")

                if (body?.success == true) {
                    // ⚠️ Обратите внимание: "cart_item" с нижним подчеркиванием
                    val cartItemData = body.cart_item

                    if (cartItemData != null) {
                        println("🔵 [CartRepository] CartItem Data: $cartItemData")

                        val addedItem = cartItemData.toDomain().copy(
                            productImage = buildFullImageUrl(cartItemData.product.mainImageUrl)
                        )

                        updateCacheAfterAdd(addedItem)
                        Result.success(addedItem)
                    } else {
                        println("⚠️ [CartRepository] cart_item is null!")
                        // Временное решение - создаем mock item
                        val mockItem = CartItem(
                            id = "temp_$productId",
                            productId = productId,
                            productName = "Товар добавлен",
                            productImage = "",
                            price = 0.0,
                            quantity = quantity,
                            size = null,
                            color = null,
                            variantId = variantId
                        )
                        updateCacheAfterAdd(mockItem)
                        Result.success(mockItem)
                    }
                } else {
                    val errorMsg = body?.error ?: body?.message ?: "Неизвестная ошибка"
                    println("🔴 [CartRepository] Error: $errorMsg")
                    Result.failure(Exception(errorMsg))
                }
            } else {
                val errorMsg = "HTTP ошибка: ${response.code()}"
                println("🔴 [CartRepository] HTTP Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            println("🔴 [CartRepository] Exception: ${e.message}")
            e.printStackTrace()
            Result.failure(Exception("Ошибка сети: ${e.message}"))
        }
    }

    override suspend fun updateCartItem(cartItemId: String, quantity: Int): Result<CartItem> {
        return try {
            val response = apiService.updateCartItem(
                cartItemId,
                UpdateCartItemRequest(quantity = quantity)
            )

            if (response.isSuccessful) {
                val body = response.body()

                // Используем cart_item как в модели
                if (body?.success == true && body.cart_item != null) {
                    val updatedItem = body.cart_item.toDomain().copy(
                        productImage = buildFullImageUrl(body.cart_item.product.mainImageUrl)
                    )

                    // Update local cache
                    updateCacheAfterUpdate(updatedItem)

                    Result.success(updatedItem)
                } else {
                    Result.failure(Exception(body?.error ?: "Не удалось обновить товар"))
                }
            } else {
                Result.failure(Exception("HTTP ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при обновлении корзины: ${e.message}"))
        }
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Boolean> {
        return try {
            val response = apiService.removeFromCart(cartItemId)

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    // Update cache
                    updateCacheAfterRemove(cartItemId)
                    Result.success(true)
                } else {
                    Result.failure(Exception(body?.error ?: "Не удалось удалить товар"))
                }
            } else {
                Result.failure(Exception("HTTP ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при удалении из корзины: ${e.message}"))
        }
    }

    override suspend fun clearCart(): Result<Boolean> {
        return try {
            val response = apiService.clearCart()

            if (response.isSuccessful) {
                val body = response.body()

                if (body?.success == true) {
                    // Clear cache
                    _cartItems.value = emptyList()
                    _cartTotal.value = 0.0
                    _cartItemsCount.value = 0

                    Result.success(true)
                } else {
                    Result.failure(Exception(body?.error ?: "Не удалось очистить корзину"))
                }
            } else {
                Result.failure(Exception("HTTP ошибка: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка при очистке корзины: ${e.message}"))
        }
    }

    override suspend fun getCartTotal(): Result<Double> {
        return Result.success(_cartTotal.value)
    }

    override suspend fun getCartItemsCount(): Result<Int> {
        return Result.success(_cartItemsCount.value)
    }

    override suspend fun syncCartWithServer(): Result<Boolean> {
        return getCartItems().map { true }
    }

    // Helper methods
    private fun updateCache(items: List<CartItem>) {
        _cartItems.value = items
        _cartTotal.value = items.sumOf { it.totalPrice }
        _cartItemsCount.value = items.sumOf { it.quantity }
    }

    private fun updateCacheAfterAdd(newItem: CartItem) {
        val currentItems = _cartItems.value.toMutableList()
        val existingIndex = currentItems.indexOfFirst {
            it.productId == newItem.productId && it.variantId == newItem.variantId
        }

        if (existingIndex != -1) {
            currentItems[existingIndex] = newItem
        } else {
            currentItems.add(newItem)
        }

        updateCache(currentItems)
    }

    private fun updateCacheAfterUpdate(updatedItem: CartItem) {
        val currentItems = _cartItems.value.toMutableList()
        val index = currentItems.indexOfFirst { it.id == updatedItem.id }

        if (index != -1) {
            currentItems[index] = updatedItem
            updateCache(currentItems)
        }
    }

    private fun updateCacheAfterRemove(cartItemId: String) {
        val currentItems = _cartItems.value.filter { it.id != cartItemId }
        updateCache(currentItems)
    }

    // Метод для формирования полного URL изображения (как в ProductResponse)
    private fun buildFullImageUrl(imagePath: String?): String {
        if (imagePath.isNullOrEmpty()) {
            return "https://via.placeholder.com/150"
        }

        if (imagePath.startsWith("http")) {
            return imagePath
        }

        val baseUrl = AppConfig.BASE_URL

        return if (imagePath.startsWith("/")) {
            "$baseUrl$imagePath"
        } else {
            "$baseUrl/$imagePath"
        }
    }
}