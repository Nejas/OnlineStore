package com.example.onlinestore.data.remote.models.requests

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UpdateCartItemRequest(
    @Json(name = "quantity") val quantity: Int
)