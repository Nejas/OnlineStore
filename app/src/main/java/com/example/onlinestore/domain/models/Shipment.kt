package com.example.onlinestore.domain.models

data class Shipment(
    val id: String,
    val trackingNumber: String?,
    val status: String,
    val carrier: String?,
    val estimatedDelivery: Long?,
    val actualDelivery: Long?,
    val shippingCost: Double,
    val deliveryAddress: String?
) {
    val formattedEstimatedDelivery: String?
        get() = estimatedDelivery?.let {
            java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(it))
        }

    val formattedActualDelivery: String?
        get() = actualDelivery?.let {
            java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
                .format(java.util.Date(it))
        }
}