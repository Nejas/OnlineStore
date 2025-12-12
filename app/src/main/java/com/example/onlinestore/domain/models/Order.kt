package com.example.onlinestore.domain.models

data class Order(
    val id: String,
    val orderNumber: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String? = null,
    val status: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val finalAmount: Double,
    val orderDate: Long,
    val shippingAddress: String,
    val customerNotes: String? = null,
    val items: List<OrderItem> = emptyList(),
    val shipments: List<Shipment> = emptyList()
) {
    val isDelivered: Boolean
        get() = status == "delivered" || shipments.any { it.status == "delivered" }

    val hasActiveShipment: Boolean
        get() = shipments.any {
            it.status in listOf("pending", "processing", "in_transit", "out_for_delivery")
        }

    val totalItems: Int
        get() = items.sumOf { it.quantity }
}

data class OrderItem(
    val id: String,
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
) {
    val formattedPrice: String
        get() = String.format("%.2f ₽", totalPrice)

    fun toCartItem(): CartItem =
        CartItem(
            id = id,
            productId = productId,
            productName = productName,
            productImage = productImage.orEmpty(),
            variantId = variantId,
            size = size,
            color = color,
            price = unitPrice,
            quantity = quantity
        )
}

