package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.AuthResponse
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "token") val token: String,
    @Json(name = "user") val user: UserResponse

){fun toDomain(): AuthResponse {
    return AuthResponse(
        token = this.token,
        user = this.user.toDomain()
    ) }
}
