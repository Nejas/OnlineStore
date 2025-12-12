package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.data.config.AppConfig.buildFullImageUrl
import com.example.onlinestore.domain.models.OrderItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OrderItemResponse(
    @Json(name = "id") val orderItemId: String,
    @Json(name = "product_id") val productId: String,
    @Json(name = "product_name") val productName: String,
    @Json(name = "product_sku") val productSku: String,
    @Json(name = "product_image") val mainImageUrl: String? = null,
    @Json(name = "variant_id") val variantId: String? = null,
    @Json(name = "size") val size: String? = null,
    @Json(name = "color") val color: String? = null,
    @Json(name = "quantity") val quantity: Int,
    @Json(name = "unit_price") val unitPrice: Double,
    @Json(name = "total_price") val totalPrice: Double
) {
    fun toDomain(): OrderItem {
        return OrderItem(
            id = orderItemId,
            productId = productId,
            productName = productName,
            productSku = productSku,
            productImage = buildFullImageUrl(mainImageUrl),
            variantId = variantId,
            size = size,
            color = color,
            quantity = quantity,
            unitPrice = unitPrice,
            totalPrice = totalPrice
        )
    }
}