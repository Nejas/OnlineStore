package com.example.onlinestore.data.repository

import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.requests.AddressRequest
import com.example.onlinestore.domain.models.UserAddress
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IAddressRepository
import javax.inject.Inject

class AddressRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val userPreferences: com.example.onlinestore.data.local.datastore.UserPreferences
) : IAddressRepository {

    override suspend fun getUserAddresses(userId: String): Resource<List<UserAddress>> {
        return try {
            println("DEBUG: AddressRepository.getUserAddresses вызван для userId: $userId")

            val response = apiService.getUserAddresses(userId)
            println("DEBUG: Ответ API: ${response.isSuccessful}, код: ${response.code()}")

            if (response.isSuccessful) {
                val apiResponse = response.body()
                println("DEBUG: Тело ответа: $apiResponse")

                if (apiResponse?.success == true && apiResponse.data != null) {
                    val addresses = apiResponse.data.map { it.toDomain() }
                    println("DEBUG: Адресов преобразовано: ${addresses.size}")
                    Resource.Success(addresses)
                } else {
                    val errorMsg = apiResponse?.error ?: "Ошибка получения адресов"
                    println("DEBUG: Ошибка в ответе: $errorMsg")
                    Resource.Error(errorMsg)
                }
            } else {
                val errorMsg = "Ошибка сервера: ${response.code()} - ${response.message()}"
                println("DEBUG: $errorMsg")
                Resource.Error(errorMsg)
            }
        } catch (e: Exception) {
            println("DEBUG: Исключение в getUserAddresses: ${e.message}")
            e.printStackTrace()
            Resource.Error(e.message ?: "Ошибка сети")
        }
    }

    override suspend fun getAddressById(addressId: String): Resource<UserAddress> {
        return try {
            // TODO: Реализовать API метод для получения адреса по ID
            println("DEBUG: getAddressById не реализован для addressId: $addressId")
            Resource.Error("Метод не реализован")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения адреса")
        }
    }

    override suspend fun addAddress(address: UserAddress): Resource<UserAddress> {
        return try {
            val userId = userPreferences.getUser()?.userId ?: return Resource.Error("Пользователь не найден")

            println("DEBUG: Добавление адреса для userId: $userId")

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
            println("DEBUG: Ответ на добавление адреса: ${response.isSuccessful}")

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
        return try {
            // TODO: Реализовать API метод для установки адреса по умолчанию
            Resource.Error("Метод не реализован")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка установки адреса по умолчанию")
        }
    }

    override suspend fun setDefaultBillingAddress(addressId: String): Resource<Boolean> {
        return try {
            // TODO: Реализовать API метод для установки адреса по умолчанию
            Resource.Error("Метод не реализован")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка установки адреса по умолчанию")
        }
    }
}