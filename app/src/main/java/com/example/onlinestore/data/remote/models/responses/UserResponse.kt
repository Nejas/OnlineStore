package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.User
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// data/remote/models/responses/UserResponse.kt
@JsonClass(generateAdapter = true)
data class UserResponse(
    @Json(name = "user_id") val userId: String,
    @Json(name = "email") val email: String,
    @Json(name = "first_name") val firstName: String,
    @Json(name = "last_name") val lastName: String,
    @Json(name = "middle_name") val middle_name: String? = null,
    @Json(name = "user_role") val userRole: String,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "is_active") val isActive: Boolean = true,
    @Json(name = "created_at") val createdAt: String? = null
) {
    fun toDomain(): User {
        return User(
            id = userId,
            email = email,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            role = userRole,
            isActive = isActive,
            createdAt = createdAt?.let { parseDate(it) }
        )
    }

    private fun parseDate(dateString: String): Long? {
        return try {
            // Simple date parsing - adjust format as needed
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                .parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }
}