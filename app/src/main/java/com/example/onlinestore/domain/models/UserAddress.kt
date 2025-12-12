package com.example.onlinestore.domain.models

data class UserAddress(
    val id: String,
    val userId: String,
    val addressType: String,
    val isDefaultShipping: Boolean,
    val recipientName: String,
    val recipientPhone: String,
    val country: String,
    val region: String?,
    val city: String,
    val street: String,
    val house: String,
    val building: String?,
    val apartment: String?,
    val postalCode: String?,
    val isActive: Boolean = true
) {
    val formattedAddress: String
        get() = buildString {
            append("$recipientName, тел: $recipientPhone\n")
            if (!country.isNullOrEmpty()) append("$country, ")
            if (!city.isNullOrEmpty()) append("$city, ")
            if (!street.isNullOrEmpty()) append("ул. $street, ")
            if (!house.isNullOrEmpty()) append("д. $house")
            if (!building.isNullOrEmpty()) append(" к. $building")
            if (!apartment.isNullOrEmpty()) append(" кв. $apartment")
            if (!postalCode.isNullOrEmpty()) append(" ($postalCode)")
        }.trim()

    val shortAddress: String
        get() = "$city, ул. $street, д. $house" + (apartment?.let { ", кв. $it" } ?: "")
}