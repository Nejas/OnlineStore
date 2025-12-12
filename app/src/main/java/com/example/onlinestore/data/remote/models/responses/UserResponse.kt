package com.example.onlinestore.data.remote.models.responses

import com.example.onlinestore.domain.models.User
import com.example.onlinestore.domain.models.UserAddress
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class UserWrapper(
    @Json(name = "user")
    val user: UserResponse
)

@JsonClass(generateAdapter = true)
data class UserResponse(
    @Json(name = "user_id") val userId: String,
    @Json(name = "email") val email: String,
    @Json(name = "first_name") val firstName: String,
    @Json(name = "last_name") val lastName: String,
    @Json(name = "middle_name") val middleName: String? = null,
    @Json(name = "user_role") val userRole: String,
    @Json(name = "phone") val phone: String? = null,
    @Json(name = "is_active") val isActive: Boolean = true,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "addresses") val addresses: List<UserAddressResponse> = emptyList()
) {
    fun toDomain(): User {
        return User(
            id = userId,
            email = email,
            firstName = firstName.trim(),
            lastName = lastName.trim(),
            middleName = middleName?.trim(),
            phone = phone,
            role = userRole,
            isActive = isActive,
            createdAt = createdAt?.let { parseDate(it) },
            addresses = addresses.map { it.formattedAddress }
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
data class UserAddressResponse(
    @Json(name = "address_id") val address_id: String,
    @Json(name = "address_type") val address_type: String,
    @Json(name = "is_default_shipping") val is_default_shipping: Boolean,
    @Json(name = "recipient_name") val recipient_name: String,
    @Json(name = "recipient_phone") val recipient_phone: String,
    @Json(name = "country") val country: String,
    @Json(name = "region") val region: String?,
    @Json(name = "city") val city: String,
    @Json(name = "postal_code") val postal_code: String?,
    @Json(name = "street") val street: String,
    @Json(name = "house") val house: String,
    @Json(name = "building") val building: String?,
    @Json(name = "apartment") val apartment: String?,
    @Json(name = "entrance") val entrance: String?,
    @Json(name = "floor") val floor: String?,
    @Json(name = "intercom") val intercom: String?,
    @Json(name = "landmark") val landmark: String?,
    @Json(name = "delivery_instructions") val deliveryInstructions: String?,
    @Json(name = "is_active") val is_active: Boolean,
    @Json(name = "created_at") val createdAt: String,
    @Json(name = "updated_at") val updatedAt: String
) {
    fun toDomain(): UserAddress {
        return UserAddress(
            id = address_id,
            userId = "",
            addressType = address_type,
            isDefaultShipping = is_default_shipping,
            recipientName = recipient_name,
            recipientPhone = recipient_phone,
            country = country,
            region = region,
            city = city,
            street = street,
            house = house,
            building = building,
            apartment = apartment,
            postalCode = postal_code,
            isActive = is_active
        )
    }

    val formattedAddress: String
        get() = buildString {
            append("$recipient_name, тел: $recipient_phone\n")
            if (!country.isNullOrEmpty()) append("$country, ")
            if (!city.isNullOrEmpty()) append("$city, ")
            if (!street.isNullOrEmpty()) append("ул. $street, ")
            if (!house.isNullOrEmpty()) append("д. $house")
            if (!building.isNullOrEmpty()) append(" к. $building")
            if (!apartment.isNullOrEmpty()) append(" кв. $apartment")
        }.trim().trimEnd(',')

    val shortAddress: String
        get() = buildString {
            append(city)
            if (!street.isNullOrEmpty()) append(", $street")
            if (!house.isNullOrEmpty()) append(", д. $house")
        }
}
