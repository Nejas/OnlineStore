package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.Shipment
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ShipmentResponse(
    @Json(name = "shipment_id") val shipmentId: String,
    @Json(name = "tracking_number") val trackingNumber: String? = null,
    @Json(name = "status") val status: String,
    @Json(name = "carrier") val carrier: String? = null,
    @Json(name = "estimated_delivery") val estimatedDelivery: String? = null,
    @Json(name = "actual_delivery") val actualDelivery: String? = null,
    @Json(name = "shipping_cost") val shippingCost: Double,
    @Json(name = "delivery_address") val deliveryAddress: String? = null
) {
    fun toDomain(): Shipment {
        return Shipment(
            id = shipmentId,
            trackingNumber = trackingNumber,
            status = status,
            carrier = carrier,
            estimatedDelivery = estimatedDelivery?.let { parseDate(it) },
            actualDelivery = actualDelivery?.let { parseDate(it) },
            shippingCost = shippingCost,
            deliveryAddress = deliveryAddress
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