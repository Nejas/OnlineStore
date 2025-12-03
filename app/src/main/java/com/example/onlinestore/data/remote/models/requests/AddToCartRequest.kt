package com.example.onlinestore.data.remote.models.requests

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AddToCartRequest(
    @Json(name = "product_id") val productId: String,
    @Json(name = "variant_id") val variantId: String? = null,
    @Json(name = "quantity") val quantity: Int = 1
)