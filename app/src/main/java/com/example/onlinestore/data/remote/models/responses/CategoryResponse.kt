package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Category
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CategoryResponse(
    @Json(name = "category_id") val categoryId: String,
    @Json(name = "name") val name: String,
    @Json(name = "description") val description: String? = null,
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "parent_id") val parentId: String? = null,
    @Json(name = "parent_name") val parentName: String? = null,
    @Json(name = "sort_order") val sortOrder: Int = 0,
    @Json(name = "is_active") val isActive: Boolean = true
) {
    fun toDomain(): Category {
        return Category(
            id = categoryId,
            name = name,
            description = description,
            imageUrl = imageUrl,
            parentId = parentId,
            parentName = parentName,
            sortOrder = sortOrder,
            isActive = isActive
        )
    }
}