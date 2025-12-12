package com.example.onlinestore.data.remote.models.requests

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CreateOrderRequest(
    @Json(name = "user_id") val user_id: String,
    @Json(name = "shipping_address_id") val shipping_address_id: String,
    @Json(name = "items") val items: List<OrderItemRequest>,
    @Json(name = "payment_method") val payment_method: String,
    @Json(name = "customer_notes") val customer_notes: String? = null,
    @Json(name = "shipping_amount") val shipping_amount: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OrderItemRequest(
    @Json(name = "product_id") val product_id: String,
    @Json(name = "variant_id") val variant_id: String? = null,
    @Json(name = "quantity") val quantity: Int
)

