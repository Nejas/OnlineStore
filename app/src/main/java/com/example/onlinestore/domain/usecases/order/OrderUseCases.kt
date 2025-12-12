package com.example.onlinestore.domain.usecases.order

import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.OrderStatusHistory
import com.example.onlinestore.domain.models.OrdersPagedResponse
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IOrderRepository
import com.example.onlinestore.data.local.datastore.UserPreferences
import com.example.onlinestore.domain.models.OrderStats
import javax.inject.Inject

class OrderUseCases @Inject constructor(
    private val repository: IOrderRepository,
    private val userPreferences: UserPreferences
) {

    suspend fun getOrders(userId: String? = null): Resource<List<Order>> {
        return repository.getOrders(userId)
    }

    suspend fun getOrdersWithPagination(
        page: Int = 1,
        limit: Int = 10,
        status: String? = null,
        userId: String? = null
    ): Resource<OrdersPagedResponse> {
        return repository.getOrdersWithPagination(page, limit, status, userId)
    }

    suspend fun getOrderById(orderId: String): Resource<Order> {
        return repository.getOrderById(orderId)
    }

    suspend fun createOrder(
        shippingAddressId: String,
        paymentMethod: String,
        customerNote: String? = null
    ): Resource<Order> {
        return repository.createOrder(shippingAddressId, paymentMethod, customerNote)
    }

    suspend fun cancelOrder(orderId: String): Resource<Boolean> {
        return repository.cancelOrder(orderId)
    }

    suspend fun getOrderStatusHistory(orderId: String): Resource<List<OrderStatusHistory>> {
        return repository.getOrderStatusHistory(orderId)
    }

    // Улучшенный метод для получения заказов пользователя
    suspend fun getUserOrders(userId: String): Resource<List<Order>> {
        return repository.getOrders(userId)
    }

    // Получаем заказы текущего пользователя
    suspend fun getMyOrders(): Resource<List<Order>> {
        val user = userPreferences.getUser() ?: return Resource.Error("Пользователь не авторизован")
        return repository.getOrders(user.userId)
    }

    // Получаем заказы текущего пользователя с пагинацией
    suspend fun getMyOrdersWithPagination(
        page: Int = 1,
        limit: Int = 10,
        status: String? = null
    ): Resource<OrdersPagedResponse> {
        val user = userPreferences.getUser() ?: return Resource.Error("Пользователь не авторизован")
        return repository.getOrdersWithPagination(page, limit, status, user.userId)
    }

    // Вспомогательные методы
    suspend fun getUserOrdersWithPagination(
        userId: String,
        page: Int = 1,
        limit: Int = 10,
        status: String? = null
    ): Resource<OrdersPagedResponse> {
        return repository.getOrdersWithPagination(page, limit, status, userId)
    }

    fun validateOrderData(
        shippingAddressId: String?,
        billingAddressId: String?,
        paymentMethod: String?
    ): List<String> {
        val errors = mutableListOf<String>()

        if (shippingAddressId.isNullOrEmpty()) {
            errors.add("Выберите адрес доставки")
        }

        if (billingAddressId.isNullOrEmpty()) {
            errors.add("Выберите адрес для счетов")
        }

        if (paymentMethod.isNullOrEmpty()) {
            errors.add("Выберите способ оплаты")
        }

        return errors
    }

    // Проверяем, принадлежит ли заказ текущему пользователю
    suspend fun isMyOrder(orderId: String): Resource<Boolean> {
        return try {
            val user = userPreferences.getUser() ?: return Resource.Error("Пользователь не найден")
            val orderResult = getOrderById(orderId)

            return when (orderResult) {
                is Resource.Success -> {
                    Resource.Success(true)
                }
                is Resource.Error -> {
                    val errorMessage = orderResult.message ?: "Ошибка получения заказа"
                    Resource.Error(errorMessage)
                }
                is Resource.Loading -> {
                    Resource.Loading()
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка проверки заказа")
        }
    }

    // Получаем статистику заказов пользователя
    suspend fun getUserOrderStats(userId: String): Resource<OrderStats> {
        return try {
            val ordersResult = getOrders(userId)

            return when (ordersResult) {
                is Resource.Success -> {
                    // Используем safe call для data
                    val orders = ordersResult.data ?: emptyList()
                    val stats = OrderStats(
                        totalOrders = orders.size,
                        totalAmount = orders.sumOf { it.finalAmount },
                        pendingOrders = orders.count {
                            it.status == "new" || it.status == "processing"
                        },
                        deliveredOrders = orders.count { it.status == "delivered" }
                    )
                    Resource.Success(stats)
                }
                is Resource.Error -> {
                    val errorMessage = ordersResult.message ?: "Ошибка получения заказов"
                    Resource.Error(errorMessage)
                }
                is Resource.Loading -> {
                    Resource.Loading()
                }
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения статистики")
        }
    }
}

// Модель для статистики
