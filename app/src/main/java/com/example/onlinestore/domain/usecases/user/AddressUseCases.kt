package com.example.onlinestore.domain.usecases.user

import com.example.onlinestore.domain.models.UserAddress
import com.example.onlinestore.domain.repository.IAddressRepository
import javax.inject.Inject

class AddressUseCases @Inject constructor(
    private val repository: IAddressRepository
) {
    suspend fun getUserAddresses(userId: String) = repository.getUserAddresses(userId)
    suspend fun getAddressById(addressId: String) = repository.getAddressById(addressId)
    suspend fun addAddress(address: UserAddress) = repository.addAddress(address)
    suspend fun updateAddress(address: UserAddress) = repository.updateAddress(address)
    suspend fun deleteAddress(addressId: String) = repository.deleteAddress(addressId)
    suspend fun setDefaultShippingAddress(addressId: String) = repository.setDefaultShippingAddress(addressId)
    suspend fun setDefaultBillingAddress(addressId: String) = repository.setDefaultBillingAddress(addressId)

    suspend fun createUserAddress(
        recipientName: String,
        recipientPhone: String,
        country: String = "Россия",
        city: String,
        street: String,
        house: String,
        building: String? = null,
        apartment: String? = null,
        postalCode: String? = null,
        addressType: String = "shipping",
        isDefaultShipping: Boolean = false,
        isDefaultBilling: Boolean = false
    ): UserAddress {
        return UserAddress(
            id = "",
            userId = "",
            addressType = addressType,
            isDefaultShipping = isDefaultShipping,
            recipientName = recipientName,
            recipientPhone = recipientPhone,
            country = country,
            region = null,
            city = city,
            street = street,
            house = house,
            building = building,
            apartment = apartment,
            postalCode = postalCode
        )
    }
}