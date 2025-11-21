package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Brand
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// data/remote/models/responses/BrandResponse.kt
@JsonClass(generateAdapter = true)
data class BrandResponse(
    @Json(name = "brand_id") val brandId: String,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String? = null,
    @Json(name = "logo_url") val logoUrl: String? = null,
    @Json(name = "website") val website: String? = null,
    @Json(name = "is_active") val isActive: Boolean = true
) {
    fun toDomain(): Brand {
        return Brand(
            id = brandId,
            name = name,
            description = description,
            logoUrl = logoUrl,
            website = website,
            isActive = isActive
        )
    }
}