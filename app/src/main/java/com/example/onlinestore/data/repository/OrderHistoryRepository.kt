package com.example.onlinestore.data.repository

import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.domain.models.OrderStatusHistory
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IOrderHistoryRepository
import javax.inject.Inject

class OrderHistoryRepository @Inject constructor(
    private val apiService: StoreApiService
) : IOrderHistoryRepository {

    override suspend fun getOrderStatusHistory(orderId: String): Resource<List<OrderStatusHistory>> {
        return try {
            val response = apiService.getOrderStatusHistory(orderId)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true && apiResponse.data != null) {
                    Resource.Success(apiResponse.data.map { it.toDomain() })
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка получения истории статусов")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка сети")
        }
    }
}