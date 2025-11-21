// data/repository/CartRepository.kt
package com.example.onlinestore.data.repository

import com.example.onlinestore.data.local.database.dao.CartDao
import com.example.onlinestore.data.local.database.entities.toDomain
import com.example.onlinestore.data.local.database.entities.toEntity
import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.domain.models.CartItem
import com.example.onlinestore.domain.repository.ICartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CartRepository @Inject constructor(
    private val cartDao: CartDao,
    private val apiService: StoreApiService
) : ICartRepository {

    override suspend fun getCartItems(): Result<List<CartItem>> {
        return try {
            val cartItems = cartDao.getCartItems().map { it.toDomain() }
            Result.success(cartItems)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addToCart(productId: String, variantId: String?, quantity: Int): Result<CartItem> {
        return try {
            // Получаем информацию о продукте из API
            val productResponse = apiService.getProductDetail(productId)

            if (!productResponse.isSuccessful || productResponse.body()?.success != true) {
                return Result.failure(Exception("Не удалось получить информацию о товаре"))
            }

            val apiResponse = productResponse.body()!!
            val productData = apiResponse.data
            if (productData == null) {
                return Result.failure(Exception("Товар не найден"))
            }

            val product = productData.toDomain()
            val selectedVariant = product.variants.find { it.id == variantId }

            // Проверяем доступность товара
            if (!isProductAvailable(product, selectedVariant, quantity)) {
                return Result.failure(Exception("Товар недоступен в запрошенном количестве"))
            }

            // Рассчитываем итоговую цену с учетом варианта
            val finalPrice = product.price + (selectedVariant?.priceAdjustment ?: 0.0)

            val cartItem = CartItem(
                id = generateCartItemId(),
                productId = productId,
                productName = product.name,
                productImage = product.imageUrl,
                variantId = selectedVariant?.id,
                size = selectedVariant?.size,
                color = selectedVariant?.color,
                price = finalPrice,
                quantity = quantity
            )

            // Проверяем, есть ли уже такой товар в корзине
            val existingItem = cartDao.getCartItemByProduct(productId, variantId)
            return if (existingItem != null) {
                // Обновляем количество
                val newQuantity = existingItem.quantity + quantity
                cartDao.updateQuantity(existingItem.id, newQuantity)
                val updatedItem = existingItem.copy(quantity = newQuantity).toDomain()
                Result.success(updatedItem)
            } else {
                // Добавляем новый товар
                val entity = cartItem.toEntity()
                cartDao.insert(entity)
                Result.success(cartItem)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Не удалось добавить товар в корзину: ${e.message}"))
        }
    }

    override suspend fun updateCartItem(cartItemId: String, quantity: Int): Result<CartItem> {
        return try {
            if (quantity <= 0) {
                cartDao.delete(cartItemId)
                return Result.failure(Exception("Товар удален из корзины"))
            }

            cartDao.updateQuantity(cartItemId, quantity)
            val updatedItem = cartDao.getCartItem(cartItemId)?.toDomain()
            if (updatedItem != null) {
                Result.success(updatedItem)
            } else {
                Result.failure(Exception("Товар в корзине не найден"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeFromCart(cartItemId: String): Result<Boolean> {
        return try {
            cartDao.delete(cartItemId)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCart(): Result<Boolean> {
        return try {
            cartDao.clearCart()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCartTotal(): Result<Double> {
        return try {
            val total = cartDao.getCartTotal() ?: 0.0
            Result.success(total)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCartItemsCount(): Result<Int> {
        return try {
            val count = cartDao.getCartItemsCount()
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun syncCartWithServer(): Result<Boolean> {
        return try {
            // Временная реализация - в будущем можно добавить синхронизацию с сервером
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка синхронизации корзины: ${e.message}"))
        }
    }

    // Flow методы для реактивного обновления UI
    override fun observeCartItems(): Flow<List<CartItem>> {
        return cartDao.observeCartItems().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeCartTotal(): Flow<Double> {
        return cartDao.observeCartTotal().map { total ->
            total ?: 0.0
        }
    }

    override fun observeCartItemsCount(): Flow<Int> {
        return cartDao.observeCartItemsCount()
    }

    // Private helper functions
    private fun generateCartItemId(): String {
        return "cart_${System.currentTimeMillis()}_${(0..1000).random()}"
    }

    private fun isProductAvailable(
        product: com.example.onlinestore.domain.models.Product,
        variant: com.example.onlinestore.domain.models.ProductVariant?,
        quantity: Int
    ): Boolean {
        return if (variant != null) {
            variant.stockQuantity >= quantity
        } else {
            product.stock >= quantity
        }
    }
}