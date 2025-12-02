package com.example.onlinestore.domain.models

import com.example.onlinestore.data.local.database.entities.ProductEntity

data class Product(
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
    val isFeatured: Boolean = false,
    val variants: List<ProductVariant> = emptyList(),
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false

){
    fun toEntity(): ProductEntity {
        return ProductEntity(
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
            isFeatured = isFeatured
        )
    }
}

data class ProductVariant(
    val id: String,
    val size: String? = null,
    val color: String? = null,
    val colorHex: String? = null,
    val priceAdjustment: Double = 0.0,
    val stockQuantity: Int = 0,
    val sku: String
)