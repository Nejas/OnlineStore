    package com.example.onlinestore.data.remote.api
    import com.example.onlinestore.data.remote.models.requests.AddToCartRequest
    import com.example.onlinestore.data.remote.models.requests.CreateOrderRequest
    import com.example.onlinestore.data.remote.models.requests.LoginRequest
    import com.example.onlinestore.data.remote.models.requests.RegisterRequest
    import com.example.onlinestore.data.remote.models.requests.UpdateCartItemRequest
    import com.example.onlinestore.data.remote.models.requests.UpdateUserRequest
    import com.example.onlinestore.data.remote.models.responses.*
    import retrofit2.Response
    import retrofit2.http.Body
    import retrofit2.http.DELETE
    import retrofit2.http.GET
    import retrofit2.http.POST
    import retrofit2.http.PUT
    import retrofit2.http.Path
    import retrofit2.http.Query

    interface StoreApiService {
        @POST("auth/login")
        suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
        // Auth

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
        suspend fun getProductDetail(@Path("id") productId: String
        ): Response<ProductDetailResponse>

        // Categories
        @GET("categories")
        suspend fun getCategories(): Response<ApiResponse<List<CategoryResponse>>>

        // Brands
        @GET("brands")
        suspend fun getBrands(): Response<ApiResponse<List<BrandResponse>>>

        // Orders
        @GET("orders")
        suspend fun getOrders(
            @Query("page") page: Int = 1,
            @Query("limit") limit: Int = 10,
            @Query("status") status: String? = null
        ): Response<ApiResponse<OrdersResponse>>

        @GET("orders/{id}")
        suspend fun getOrderDetail(@Path("id") orderId: String): Response<ApiResponse<OrderResponse>>

        @POST("orders")
        suspend fun createOrder(@Body request: CreateOrderRequest): Response<ApiResponse<OrderResponse>>

        // User
        @GET("users/{id}")
        suspend fun getUserProfile(@Path("id") userId: String): Response<UserWrapper>

        @PUT("users/{id}")
        suspend fun updateUserProfile(
            @Path("id") userId: String,
            @Body request: UpdateUserRequest
        ): Response<UserWrapper>

        // Customer orders
        @GET("users/{id}/orders")
        suspend fun getCustomerOrders(@Path("id") userId: String): Response<ApiResponse<List<OrderResponse>>>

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

