package com.example.onlinestore.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.onlinestore.domain.models.CartItem

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey
    val id: String,
    val productId: String,
    val productName: String,
    val productImage: String,
    val variantId: String?,
    val size: String?,
    val color: String?,
    val price: Double,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

fun CartItemEntity.toDomain(): CartItem {
    return CartItem(
        id = this.id,
        productId = this.productId,
        productName = this.productName,
        productImage = this.productImage,
        variantId = this.variantId,
        size = this.size,
        color = this.color,
        price = this.price,
        quantity = this.quantity
    )
}

fun CartItem.toEntity(): CartItemEntity {
    return CartItemEntity(
        id = this.id.ifEmpty { generateCartItemId() },
        productId = this.productId,
        productName = this.productName,
        productImage = this.productImage,
        variantId = this.variantId,
        size = this.size,
        color = this.color,
        price = this.price,
        quantity = this.quantity
    )
}

private fun generateCartItemId(): String {
    return "cart_${System.currentTimeMillis()}_${(0..1000).random()}"
}