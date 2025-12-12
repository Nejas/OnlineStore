package com.example.onlinestore.data.remote.models.requests

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AddressRequest(
    @Json(name = "address_type") val address_type: String = "shipping",
    @Json(name = "is_default_shipping") val is_default_shipping: Boolean = false,
    @Json(name = "is_default_billing") val is_default_billing: Boolean = false,
    @Json(name = "recipient_name") val recipient_name: String,
    @Json(name = "recipient_phone") val recipient_phone: String,
    @Json(name = "country") val country: String = "Россия",
    @Json(name = "region") val region: String? = null,
    @Json(name = "city") val city: String,
    @Json(name = "district") val district: String? = null,
    @Json(name = "postal_code") val postal_code: String? = null,
    @Json(name = "street") val street: String,
    @Json(name = "house") val house: String,
    @Json(name = "building") val building: String? = null,
    @Json(name = "apartment") val apartment: String? = null,
    @Json(name = "entrance") val entrance: String? = null,
    @Json(name = "floor") val floor: String? = null,
    @Json(name = "intercom") val intercom: String? = null,
    @Json(name = "landmark") val landmark: String? = null,
    @Json(name = "delivery_instructions") val delivery_instructions: String? = null
) {
}