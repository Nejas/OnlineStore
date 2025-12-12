// OrdersPagedResponse.kt
package com.example.onlinestore.domain.models

data class OrdersPagedResponse(
    val orders: List<Order>,
    val page: Int,
    val totalPages: Int,
    val totalCount: Int
) {
    companion object {
        // Удаляем этот метод или обновляем
        fun fromApiResponse(
            orders: List<Order>,
            page: Int,
            totalPages: Int,
            totalCount: Int
        ): OrdersPagedResponse {
            return OrdersPagedResponse(
                orders = orders,
                page = page,
                totalPages = totalPages,
                totalCount = totalCount
            )
        }
    }

    val hasNextPage: Boolean get() = page < totalPages
    val hasPreviousPage: Boolean get() = page > 1
}