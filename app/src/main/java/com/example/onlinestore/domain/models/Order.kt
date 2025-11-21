package com.example.onlinestore.domain.models

data class Order(
    val id: String,
    val orderNumber: String,
    val userId: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String? = null,
    val status: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val finalAmount: Double,
    val orderDate: Long,
    val customerAddress: String,
    val customerNotes: String? = null,
    val items: List<OrderItem> = emptyList()
)

data class OrderItem(
    val productId: String,
    val productName: String,
    val productSku: String,
    val productImage: String? = null,
    val variantId: String? = null,
    val size: String? = null,
    val color: String? = null,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)