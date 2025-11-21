// domain/models/AuthResponse.kt
package com.example.onlinestore.domain.models

data class AuthResponse(
    val token: String,
    val user: User
)