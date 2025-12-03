package com.example.onlinestore.data.remote.models.responses

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass


@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: T? = null,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)


@JsonClass(generateAdapter = true)
data class SimpleApiResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)
@JsonClass(generateAdapter = true)
data class AuthApiResponse(
    @Json(name = "token") val token: String,
    @Json(name = "user") val user: UserResponse
) {
    fun toDomain(): com.example.onlinestore.domain.models.AuthResponse {
        return com.example.onlinestore.domain.models.AuthResponse(
            token = this.token,
            user = this.user.toDomain()
        )
    }
}







