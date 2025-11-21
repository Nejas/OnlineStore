// data/local/database/dao/CartDao.kt
package com.example.onlinestore.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.onlinestore.data.local.database.entities.CartItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {

    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    suspend fun getCartItems(): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE id = :id")
    suspend fun getCartItem(id: String): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE productId = :productId AND variantId = :variantId")
    suspend fun getCartItemByProduct(productId: String, variantId: String?): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cartItem: CartItemEntity)

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: String, quantity: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT SUM(price * quantity) FROM cart_items")
    suspend fun getCartTotal(): Double?

    @Query("SELECT COUNT(*) FROM cart_items")
    suspend fun getCartItemsCount(): Int

    // Flow версии для реактивного обновления UI
    @Query("SELECT * FROM cart_items ORDER BY addedAt DESC")
    fun observeCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT SUM(price * quantity) FROM cart_items")
    fun observeCartTotal(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM cart_items")
    fun observeCartItemsCount(): Flow<Int>
}