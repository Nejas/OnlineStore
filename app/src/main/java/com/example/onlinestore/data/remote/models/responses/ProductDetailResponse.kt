package com.example.onlinestore.data.remote.models.responses

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProductDetailResponse(
    @Json(name = "product")
    val product: ProductResponse,

    @Json(name = "error")
    val error: String? = null
)