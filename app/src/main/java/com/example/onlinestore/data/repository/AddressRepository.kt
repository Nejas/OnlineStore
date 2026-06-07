package com.example.onlinestore.data.repository

import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.data.remote.models.requests.AddressRequest
import com.example.onlinestore.domain.models.UserAddress
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IAddressRepository
import javax.inject.Inject

class AddressRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val userPreferences: UserPreferences
) : IAddressRepository {

    override suspend fun getUserAddresses(userId: String): Resource<List<UserAddress>> {
        return try {

            val response = apiService.getUserAddresses(userId)

            if (response.isSuccessful) {
                val apiResponse = response.body()

                if (apiResponse?.success == true && apiResponse.data != null) {
                    val addresses = apiResponse.data.map { it.toDomain() }
                    Resource.Success(addresses)
                } else {
                    val errorMsg = apiResponse?.error ?: "Ошибка получения адресов"
                    Resource.Error(errorMsg)
                }
            } else {
                val errorMsg = "Ошибка сервера: ${response.code()} - ${response.message()}"
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка сети")
        }
    }

    override suspend fun getAddressById(addressId: String): Resource<UserAddress> {
        val userId = userPreferences.getUser()?.userId ?: return Resource.Error("Пользователь не найден")
        return when (val result = getUserAddresses(userId)) {
            is Resource.Success -> {
                result.data?.firstOrNull { it.id == addressId }?.let { Resource.Success(it) }
                    ?: Resource.Error("Адрес не найден")
            }
            is Resource.Error -> Resource.Error(result.message ?: "Ошибка получения адреса")
            is Resource.Loading -> Resource.Loading()
        }
    }

    override suspend fun addAddress(address: UserAddress): Resource<UserAddress> {
        return try {
            val userId = userPreferences.getUser()?.userId ?: return Resource.Error("Пользователь не найден")


            val request = AddressRequest(
                address_type = address.addressType,
                is_default_shipping = address.isDefaultShipping,
                recipient_name = address.recipientName,
                recipient_phone = address.recipientPhone,
                country = address.country,
                region = address.region,
                city = address.city,
                district = null,
                postal_code = address.postalCode,
                street = address.street,
                house = address.house,
                building = address.building,
                apartment = address.apartment,
                entrance = null,
                floor = null,
                intercom = null,
                landmark = null,
                delivery_instructions = null
            )

            val response = apiService.addUserAddress(userId, request)

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    Resource.Success(apiResponse.data.toDomain())
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка добавления адреса")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка добавления адреса")
        }
    }

    override suspend fun updateAddress(address: UserAddress): Resource<UserAddress> {
        return try {
            val userId = userPreferences.getUser()?.userId ?: return Resource.Error("Пользователь не найден")

            val request = AddressRequest(
                address_type = address.addressType,
                is_default_shipping = address.isDefaultShipping,
                recipient_name = address.recipientName,
                recipient_phone = address.recipientPhone,
                country = address.country,
                region = address.region,
                city = address.city,
                district = null,
                postal_code = address.postalCode,
                street = address.street,
                house = address.house,
                building = address.building,
                apartment = address.apartment,
                entrance = null,
                floor = null,
                intercom = null,
                landmark = null,
                delivery_instructions = null
            )

            val response = apiService.updateUserAddress(userId, address.id, request)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    Resource.Success(apiResponse.data.toDomain())
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка обновления адреса")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка обновления адреса")
        }
    }

    override suspend fun deleteAddress(addressId: String): Resource<Boolean> {
        return try {
            val userId = userPreferences.getUser()?.userId ?: return Resource.Error("Пользователь не найден")

            val response = apiService.deleteUserAddress(userId, addressId)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    Resource.Success(true)
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка удаления адреса")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка удаления адреса")
        }
    }

    override suspend fun setDefaultShippingAddress(addressId: String): Resource<Boolean> {
        return Resource.Error("API установки адреса доставки по умолчанию не поддерживается")
    }

    override suspend fun setDefaultBillingAddress(addressId: String): Resource<Boolean> {
        return Resource.Error("API установки платежного адреса по умолчанию не поддерживается")
    }
}
