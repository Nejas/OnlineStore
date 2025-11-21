package com.example.onlinestore.domain.models
data class Brand(
    val id: String,
    val name: String,
    val description: String? = null,
    val logoUrl: String? = null,
    val website: String? = null,
    val isActive: Boolean = true
)
