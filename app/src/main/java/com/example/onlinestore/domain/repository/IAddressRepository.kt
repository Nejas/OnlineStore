package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.UserAddress
import com.example.onlinestore.domain.models.Resource

interface IAddressRepository {
    suspend fun getUserAddresses(userId: String): Resource<List<UserAddress>>
    suspend fun getAddressById(addressId: String): Resource<UserAddress>
    suspend fun addAddress(address: UserAddress): Resource<UserAddress>
    suspend fun updateAddress(address: UserAddress): Resource<UserAddress>
    suspend fun deleteAddress(addressId: String): Resource<Boolean>
    suspend fun setDefaultShippingAddress(addressId: String): Resource<Boolean>
    suspend fun setDefaultBillingAddress(addressId: String): Resource<Boolean>
}