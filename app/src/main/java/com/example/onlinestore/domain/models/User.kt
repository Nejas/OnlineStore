package com.example.onlinestore.domain.models


data class User(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phone: String? = null,
    val role: String,
    val isActive: Boolean = true,
    val createdAt: Long? = null,
    val addresses: List<String> = emptyList()
) {
    val fullName: String
        get() = "$firstName $lastName"
}