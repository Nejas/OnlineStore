package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.OrderStatusHistory
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OrderResponse(
    @Json(name = "order_id") val orderId: String,
    @Json(name = "order_number") val orderNumber: String,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "customer_phone") val customerPhone: String? = null,
    @Json(name = "status") val status: String,
    @Json(name = "payment_status") val paymentStatus: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "final_amount") val finalAmount: Double,
    @Json(name = "order_date") val orderDate: String,
    @Json(name = "customer_notes") val customerNotes: String? = null,
    @Json(name = "shipping_address") val shippingAddress: OrderAddressResponse? = null,
    @Json(name = "items") val items: List<OrderItemResponse> = emptyList(),
    @Json(name = "shipments") val shipments: List<ShipmentResponse> = emptyList()
) {
    fun toDomain(): Order {
        return Order(
            id = orderId,
            orderNumber = orderNumber,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone,
            status = status,
            paymentStatus = paymentStatus,
            paymentMethod = paymentMethod,
            finalAmount = finalAmount,
            orderDate = parseDate(orderDate) ?: System.currentTimeMillis(),
            shippingAddress = shippingAddress?.formattedAddress ?: "Адрес не указан",
            customerNotes = customerNotes,
            items = items.map { it.toDomain() },
            shipments = shipments.map { it.toDomain() }
        )
    }

    private fun parseDate(dateString: String): Long? {
        return try {
            val formats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
            )

            for (format in formats) {
                try {
                    return java.text.SimpleDateFormat(format, java.util.Locale.getDefault())
                        .parse(dateString)?.time
                } catch (e: Exception) {
                    continue
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}


@JsonClass(generateAdapter = true)
data class OrderStatusHistoryResponse(
    @Json(name = "history_id") val historyId: String,
    @Json(name = "order_id") val orderId: String,
    @Json(name = "old_status") val oldStatus: String?,
    @Json(name = "new_status") val newStatus: String,
    @Json(name = "changed_by_name") val changedByName: String? = null,
    @Json(name = "change_reason") val changeReason: String? = null,
    @Json(name = "created_at") val createdAt: String
) {
    fun toDomain(): OrderStatusHistory {
        return OrderStatusHistory(
            id = historyId,
            orderId = orderId,
            oldStatus = oldStatus,
            newStatus = newStatus,
            changedByName = changedByName,
            changeReason = changeReason,
            createdAt = parseDate(createdAt) ?: System.currentTimeMillis()
        )
    }

    private fun parseDate(dateString: String): Long? {
        return try {
            val formats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
            )

            for (format in formats) {
                try {
                    return java.text.SimpleDateFormat(format, java.util.Locale.getDefault())
                        .parse(dateString)?.time
                } catch (e: Exception) {
                    continue
                }
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}


@JsonClass(generateAdapter = true)
data class OrdersListResponse(
    @Json(name = "orders") val orders: List<OrderResponse>,
    @Json(name = "page") val page: Int? = null,
    @Json(name = "totalPages") val totalPages: Int? = null,
    @Json(name = "totalCount") val totalCount: Int? = null
)

@JsonClass(generateAdapter = true)
data class OrdersApiResponse(
    @Json(name = "success") val success: Boolean? = null,
    @Json(name = "data") val data: OrdersListResponse? = null,
    @Json(name = "error") val error: String? = null
)


