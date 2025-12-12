package com.example.onlinestore.data.remote.models.responses

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OrderAddressResponse(
    @Json(name = "recipient_name") val recipientName: String? = null,
    @Json(name = "recipient_phone") val recipientPhone: String? = null,
    @Json(name = "country") val country: String? = null,
    @Json(name = "region") val region: String? = null,
    @Json(name = "city") val city: String? = null,
    @Json(name = "street") val street: String? = null,
    @Json(name = "house") val house: String? = null,
    @Json(name = "apartment") val apartment: String? = null,
    @Json(name = "postal_code") val postalCode: String? = null
) {
    val formattedAddress: String
        get() = buildString {
            if (!recipientName.isNullOrEmpty() || !recipientPhone.isNullOrEmpty()) {
                append(recipientName ?: "")
                if (!recipientPhone.isNullOrEmpty()) append(", тел: $recipientPhone")
                append("\n")
            }
            if (!country.isNullOrEmpty()) append("$country, ")
            if (!city.isNullOrEmpty()) append("$city, ")
            if (!street.isNullOrEmpty()) append("ул. $street, ")
            if (!house.isNullOrEmpty()) append("д. $house")
            if (!apartment.isNullOrEmpty()) append(" кв. $apartment")
        }.trim()
}

