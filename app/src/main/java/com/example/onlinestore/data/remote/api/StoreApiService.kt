package com.example.onlinestore.data.remote.api

import com.example.onlinestore.data.remote.models.requests.*
import com.example.onlinestore.data.remote.models.responses.*
import retrofit2.Response
import retrofit2.http.*

interface StoreApiService {
    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register-simple")
    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @GET("auth/validate-token")
    suspend fun validateToken(): Response<AuthApiResponse>

    // Products
    @GET("products")
    suspend fun getProducts(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<ProductsResponse>

    @GET("products/{id}")
    suspend fun getProductDetail(@Path("id") productId: String): Response<ProductDetailResponse>

    // Categories & Brands
    @GET("categories")
    suspend fun getCategories(): Response<ApiResponse<List<CategoryResponse>>>

    @GET("brands")
    suspend fun getBrands(): Response<ApiResponse<List<BrandResponse>>>

    // Orders
    @GET("orders/customers/{id}/orders")
    suspend fun getOrders(
        @Path("id") userId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): Response<OrdersApiResponse>
    @GET("orders/{id}")
    suspend fun getOrderDetail(@Path("id") orderId: String): Response<ApiResponse<OrderResponse>>

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<ApiResponse<OrderResponse>>

    @GET("orders/{id}/status-history")
    suspend fun getOrderStatusHistory(@Path("id") orderId: String): Response<ApiResponse<List<OrderStatusHistoryResponse>>>

    // User
    @GET("users/{id}")
    suspend fun getUserProfile(@Path("id") userId: String): Response<UserWrapper>

    @PUT("users/{id}")
    suspend fun updateUserProfile(
        @Path("id") userId: String,
        @Body request: UpdateUserRequest
    ): Response<UserWrapper>

    @GET("users/{id}/addresses")
    suspend fun getUserAddresses(@Path("id") userId: String): Response<ApiResponse<List<UserAddressResponse>>>

    @POST("users/{id}/addresses")
    suspend fun addUserAddress(
        @Path("id") userId: String,
        @Body request: AddressRequest
    ): Response<ApiResponse<UserAddressResponse>>

    @PUT("users/{id}/addresses/{addressId}")
    suspend fun updateUserAddress(
        @Path("id") userId: String,
        @Path("addressId") addressId: String,
        @Body request: AddressRequest
    ): Response<ApiResponse<UserAddressResponse>>

    @DELETE("users/{id}/addresses/{addressId}")
    suspend fun deleteUserAddress(
        @Path("id") userId: String,
        @Path("addressId") addressId: String
    ): Response<SimpleApiResponse>

    // Customer orders
    @GET("users/{id}/orders")
    suspend fun getCustomerOrders(@Path("id") userId: String): Response<ApiResponse<List<OrderResponse>>>

    // Cart
    @GET("cart")
    suspend fun getCart(): Response<CartResponse>

    @POST("cart/items")
    suspend fun addToCart(@Body request: AddToCartRequest): Response<CartItemResponse>

    @PUT("cart/items/{cart_item_id}")
    suspend fun updateCartItem(
        @Path("cart_item_id") cartItemId: String,
        @Body request: UpdateCartItemRequest
    ): Response<CartItemResponse>

    @DELETE("cart/items/{cart_item_id}")
    suspend fun removeFromCart(@Path("cart_item_id") cartItemId: String): Response<SimpleApiResponse>

    @DELETE("cart/clear")
    suspend fun clearCart(): Response<SimpleApiResponse>

    @GET("cart/check-availability")
    suspend fun checkCartAvailability(): Response<CartAvailabilityResponse>
}