package com.example.onlinestore.domain.models

data class OrderStatusHistory(
    val id: String,
    val orderId: String,
    val oldStatus: String?,
    val newStatus: String,
    val changedByName: String? = null,
    val changeReason: String? = null,
    val createdAt: Long
) {
    val formattedDate: String
        get() = java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault())
            .format(java.util.Date(createdAt))

    val statusChange: String
        get() = if (oldStatus != null) {
            "$oldStatus → $newStatus"
        } else {
            "Создан: $newStatus"
        }
}