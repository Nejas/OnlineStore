package com.example.onlinestore.data.remote.models.responses

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CartAvailabilityResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "all_available") val allAvailable: Boolean,
    @Json(name = "items") val items: List<CartAvailabilityItem>? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class CartAvailabilityItem(
    @Json(name = "cart_item_id") val cartItemId: String,
    @Json(name = "is_available") val isAvailable: Boolean,
    @Json(name = "available_quantity") val availableQuantity: Int,
    @Json(name = "message") val message: String
)