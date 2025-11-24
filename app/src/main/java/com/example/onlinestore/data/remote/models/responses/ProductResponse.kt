// 📁 data/remote/models/responses/ProductResponse.kt
package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Product
import com.example.onlinestore.domain.models.ProductVariant
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.example.onlinestore.data.config.AppConfig

@JsonClass(generateAdapter = true)
data class ProductResponse(
    @Json(name = "product_id") val productId: String,
    @Json(name = "sku") val sku: String,
    @Json(name = "name") val name: String,
    @Json(name = "base_price") val basePrice: Double,
    @Json(name = "old_price") val oldPrice: Double? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "main_image_url") val mainImageUrl: String? = null,
    @Json(name = "is_active") val isActive: Boolean,
    @Json(name = "is_featured") val isFeatured: Boolean = false,
    @Json(name = "category_name") val categoryName: String? = null,
    @Json(name = "brand_name") val brandName: String? = null,
    @Json(name = "total_stock") val totalStock: Int = 0,
    @Json(name = "variants") val variants: List<ProductVariantResponse> = emptyList(),
    @Json(name = "tags") val tags: List<String>? = null
) {
    fun toDomain(): Product {
        return Product(
            id = productId,
            sku = sku,
            name = name,
            price = basePrice,
            oldPrice = oldPrice,
            description = description ?: "",
            imageUrl = buildFullImageUrl(mainImageUrl), // 🔥 Просто вызываем функцию
            category = categoryName ?: "",
            brand = brandName ?: "",
            stock = totalStock,
            isActive = isActive,
            isFeatured = isFeatured,
            variants = variants.map { it.toDomain() },
            tags = tags ?: emptyList()
        )
    }

    // 🔥 Добавляем функцию прямо здесь
    private fun buildFullImageUrl(imagePath: String?): String {
        if (imagePath.isNullOrEmpty()) {
            return "https://via.placeholder.com/150"
        }

        // Если путь уже полный URL, возвращаем как есть
        if (imagePath.startsWith("http")) {
            return imagePath
        }

        // Базовый URL - можно вынести в константу или получать из BuildConfig
        val baseUrl = AppConfig.BASE_URL

        return if (imagePath.startsWith("/")) {
            "$baseUrl$imagePath"
        } else {
            "$baseUrl/$imagePath"
        }
    }
}

@JsonClass(generateAdapter = true)
data class ProductVariantResponse(
    @Json(name = "variant_id") val variantId: String,
    @Json(name = "size_value") val sizeValue: String? = null,
    @Json(name = "color_name") val colorName: String? = null,
    @Json(name = "hex_code") val hexCode: String? = null,
    @Json(name = "price_adjustment") val priceAdjustment: Double = 0.0,
    @Json(name = "stock_quantity") val stockQuantity: Int = 0,
    @Json(name = "sku") val sku: String
) {
    fun toDomain(): ProductVariant {
        return ProductVariant(
            id = variantId,
            size = sizeValue,
            color = colorName,
            colorHex = hexCode,
            priceAdjustment = priceAdjustment,
            stockQuantity = stockQuantity,
            sku = sku
        )
    }
}

@JsonClass(generateAdapter = true)
data class ProductsResponse(
    @Json(name = "products") val products: List<ProductResponse>,
    @Json(name = "page") val page: Int,
    @Json(name = "totalPages") val totalPages: Int
)