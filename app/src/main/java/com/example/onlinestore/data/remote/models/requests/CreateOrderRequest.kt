package com.example.onlinestore.data.remote.models.requests

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CreateOrderRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "items") val items: List<OrderItemRequest>,
    @Json(name = "shipping_address") val shippingAddress: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "customer_notes") val customerNotes: String? = null
)

@JsonClass(generateAdapter = true)
data class OrderItemRequest(
    @Json(name = "product_id") val productId: String,
    @Json(name = "variant_id") val variantId: String? = null,
    @Json(name = "quantity") val quantity: Int,
    @Json(name = "price") val price: Double
)