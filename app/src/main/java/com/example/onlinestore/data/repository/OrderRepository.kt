package com.example.onlinestore.data.repository

import com.example.onlinestore.data.remote.api.StoreApiService
import com.example.onlinestore.data.remote.models.requests.CreateOrderRequest
import com.example.onlinestore.data.remote.models.requests.OrderItemRequest
import com.example.onlinestore.domain.models.Order
import com.example.onlinestore.domain.models.OrderStatusHistory
import com.example.onlinestore.domain.models.OrdersPagedResponse
import com.example.onlinestore.domain.models.Resource
import com.example.onlinestore.domain.repository.IOrderRepository
import javax.inject.Inject

class OrderRepository @Inject constructor(
    private val apiService: StoreApiService,
    private val cartRepository: com.example.onlinestore.domain.repository.ICartRepository,
    private val userPreferences: com.example.onlinestore.data.local.datastore.UserPreferences
) : IOrderRepository {

    override suspend fun getOrders(userId: String?): Resource<List<Order>> {
        return try {
            val response = apiService.getOrders(
                page = 1,
                limit = 100,
                userId = userId?:error("Нет айди полбзователя")
            )

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    // Безопасное получение данных
                    val data = apiResponse.data
                    val ordersList = data?.orders ?: emptyList()

                    // Преобразуем с проверкой на null
                    val orders = mutableListOf<Order>()
                    for (orderResponse in ordersList) {
                        try {
                            // Проверяем, что orderResponse не null
                            if (orderResponse != null) {
                                orders.add(orderResponse.toDomain())
                            }
                        } catch (e: Exception) {
                            // Пропускаем некорректные записи
                            continue
                        }
                    }

                    Resource.Success(orders)
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка получения заказов")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения заказов")
        }
    }

    override suspend fun getOrderById(orderId: String): Resource<Order> {
        return try {
            val response = apiService.getOrderDetail(orderId)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    // Проверяем, что data не null
                    val orderData = apiResponse.data
                    if (orderData != null) {
                        Resource.Success(orderData.toDomain())
                    } else {
                        Resource.Error("Данные заказа не получены")
                    }
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка получения заказа")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения заказа")
        }
    }

    override suspend fun createOrder(
        shippingAddressId: String,
        paymentMethod: String,
        customerNote: String?
    ): Resource<Order> {
        return try {
            val user = userPreferences.getUser() ?: return Resource.Error("Пользователь не найден")

            val cartItemsResult = cartRepository.getCartItems()
            if (cartItemsResult.isFailure) {
                return Resource.Error("Ошибка получения корзины")
            }

            val cartItems = cartItemsResult.getOrThrow()
            if (cartItems.isEmpty()) {
                return Resource.Error("Корзина пуста")
            }

            val request = CreateOrderRequest(
                user_id = user.userId,
                shipping_address_id = shippingAddressId,
                items = cartItems.map { item ->
                    OrderItemRequest(
                        product_id = item.productId,
                        variant_id = item.variantId,
                        quantity = item.quantity
                    )
                },
                payment_method = paymentMethod,
                customer_notes = customerNote,
                shipping_amount = 0.0
            )

            val response = apiService.createOrder(request)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    val orderData = apiResponse.data
                    if (orderData != null) {
                        cartRepository.clearCart()
                        Resource.Success(orderData.toDomain())
                    } else {
                        Resource.Error("Данные заказа не получены")
                    }
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка создания заказа")
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Resource.Error("Ошибка сервера: ${response.code()} - $errorBody")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка создания заказа")
        }
    }

    override suspend fun cancelOrder(orderId: String): Resource<Boolean> {
        return try {
            Resource.Error("Метод отмены заказа еще не реализован")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка отмены заказа")
        }
    }

    override suspend fun getOrderStatusHistory(orderId: String): Resource<List<OrderStatusHistory>> {
        return try {
            val response = apiService.getOrderStatusHistory(orderId)
            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    val historyData = apiResponse.data
                    if (historyData != null) {
                        // Преобразуем с проверкой
                        val history = mutableListOf<OrderStatusHistory>()
                        for (item in historyData) {
                            try {
                                if (item != null) {
                                    history.add(item.toDomain())
                                }
                            } catch (e: Exception) {
                                continue
                            }
                        }
                        Resource.Success(history)
                    } else {
                        Resource.Error("Данные истории не получены")
                    }
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка получения истории заказа")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения истории заказа")
        }
    }

    override suspend fun getOrdersWithPagination(
        page: Int,
        limit: Int,
        status: String?,
        userId: String?
    ): Resource<OrdersPagedResponse> {
        return try {
            val response = apiService.getOrders(
                page = page,
                limit = limit,
                userId = userId?:error("Нет айди пользователя")
            )

            if (response.isSuccessful) {
                val apiResponse = response.body()
                if (apiResponse?.success == true) {
                    val data = apiResponse.data
                    if (data != null) {
                        val ordersList = data.orders ?: emptyList()
                        val orders = ordersList.mapNotNull { orderResponse ->
                            try {
                                orderResponse?.toDomain()
                            } catch (e: Exception) {
                                null
                            }
                        }

                        val pagedResponse = OrdersPagedResponse(
                            orders = orders,
                            page = data.page ?: page,
                            totalPages = data.totalPages ?: 1,
                            totalCount = data.totalCount ?: orders.size
                        )
                        Resource.Success(pagedResponse)
                    } else {
                        Resource.Error("Данные пагинации не получены")
                    }
                } else {
                    Resource.Error(apiResponse?.error ?: "Ошибка получения заказов")
                }
            } else {
                Resource.Error("Ошибка сервера: ${response.code()}")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Ошибка получения заказов")
        }
    }
}