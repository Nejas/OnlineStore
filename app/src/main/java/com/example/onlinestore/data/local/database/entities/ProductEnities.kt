package com.example.onlinestore.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.onlinestore.domain.models.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val id: String,
    val sku: String,
    val name: String,
    val price: Double,
    val oldPrice: Double? = null,
    val description: String,
    val imageUrl: String,
    val category: String,
    val brand: String,
    val stock: Int = 0,
    val isActive: Boolean = true,
    val isFeatured: Boolean = false
) {

    fun toDomain(isFavorite: Boolean = false): Product {
        return Product(
            id = id,
            sku = sku,
            name = name,
            price = price,
            oldPrice = oldPrice,
            description = description,
            imageUrl = imageUrl,
            category = category,
            brand = brand,
            stock = stock,
            isActive = isActive,
            isFeatured = isFeatured,
            variants = emptyList(),
            tags = emptyList(),
            isFavorite = isFavorite
        )
    }
}