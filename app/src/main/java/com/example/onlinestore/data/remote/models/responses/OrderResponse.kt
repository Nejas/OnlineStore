package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.OrderItem
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OrderResponse(
    @Json(name = "order_id") val orderId: String,
    @Json(name = "order_number") val orderNumber: String,
    @Json(name = "user_id") val userId: String,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "customer_phone") val customerPhone: String? = null,
    @Json(name = "status") val status: String,
    @Json(name = "payment_status") val paymentStatus: String,
    @Json(name = "payment_method") val paymentMethod: String,
    @Json(name = "final_amount") val finalAmount: Double,
    @Json(name = "order_date") val orderDate: String,
    @Json(name = "customer_address") val customerAddress: String,
    @Json(name = "customer_notes") val customerNotes: String? = null,
    @Json(name = "items") val items: List<OrderItemResponse> = emptyList()
) {
    fun toDomain(): Order {
        return Order(
            id = orderId,
            orderNumber = orderNumber,
            userId = userId,
            customerName = customerName,
            customerEmail = customerEmail,
            customerPhone = customerPhone,
            status = status,
            paymentStatus = paymentStatus,
            paymentMethod = paymentMethod,
            finalAmount = finalAmount,
            orderDate = parseDate(orderDate) ?: System.currentTimeMillis(),
            customerAddress = customerAddress,
            customerNotes = customerNotes,
            items = items.map { it.toDomain() }
        )
    }

    private fun parseDate(dateString: String): Long? {
        return try {
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.getDefault())
                .parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }
}

@JsonClass(generateAdapter = true)
data class OrderItemResponse(
    @Json(name = "product_id") val productId: String,
    @Json(name = "product_name") val productName: String,
    @Json(name = "product_sku") val productSku: String,
    @Json(name = "main_image_url") val mainImageUrl: String? = null,
    @Json(name = "variant_id") val variantId: String? = null,
    @Json(name = "size") val size: String? = null,
    @Json(name = "color") val color: String? = null,
    @Json(name = "quantity") val quantity: Int,
    @Json(name = "unit_price") val unitPrice: Double,
    @Json(name = "total_price") val totalPrice: Double
) {
    fun toDomain(): OrderItem {
        return OrderItem(
            productId = productId,
            productName = productName,
            productSku = productSku,
            productImage = mainImageUrl,
            variantId = variantId,
            size = size,
            color = color,
            quantity = quantity,
            unitPrice = unitPrice,
            totalPrice = totalPrice
        )
    }
}


@JsonClass(generateAdapter = true)
data class OrdersResponse(
    @Json(name = "orders") val orders: List<OrderResponse>,
    @Json(name = "page") val page: Int
)