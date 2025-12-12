package com.example.onlinestore.domain.repository

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.OrderStatusHistory
import com.example.onlinestore.domain.models.OrdersPagedResponse
import com.example.onlinestore.domain.models.Resource

interface IOrderRepository {
    suspend fun getOrders(userId: String? = null): Resource<List<Order>>
    suspend fun getOrdersWithPagination(
        page: Int = 1,
        limit: Int = 10,
        status: String? = null,
        userId: String? = null
    ): Resource<OrdersPagedResponse>
    suspend fun getOrderById(orderId: String): Resource<Order>
    suspend fun createOrder(
        shippingAddressId: String,
        paymentMethod: String,
        customerNote: String? = null
    ): Resource<Order>
    suspend fun cancelOrder(orderId: String): Resource<Boolean>
    suspend fun getOrderStatusHistory(orderId: String): Resource<List<OrderStatusHistory>>
}