package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.OrderStatusHistory
import com.example.onlinestore.domain.models.Resource

interface IOrderHistoryRepository {
    suspend fun getOrderStatusHistory(orderId: String): Resource<List<OrderStatusHistory>>
}