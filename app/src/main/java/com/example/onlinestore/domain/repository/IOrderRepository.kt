package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.Resource

interface IOrderRepository {
    suspend fun getUserOrders(userId: String): Resource<List<Order>>
    suspend fun getOrderDetail(orderId: String): Resource<Order>
}