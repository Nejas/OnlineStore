package com.example.onlinestore.domain.models

data class OrderStats(
    val totalOrders: Int,
    val totalAmount: Double,
    val pendingOrders: Int,
    val deliveredOrders: Int
)