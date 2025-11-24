    package com.example.onlinestore.data.remote.api
    import com.example.onlinestore.data.remote.models.requests.CreateOrderRequest
    import com.example.onlinestore.data.remote.models.requests.LoginRequest
    import com.example.onlinestore.data.remote.models.requests.RegisterRequest
    import com.example.onlinestore.data.remote.models.requests.UpdateUserRequest
    import com.example.onlinestore.data.remote.models.responses.*
    import retrofit2.Response
    import retrofit2.http.Body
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
        ): Response<ProductResponse>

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
        suspend fun getUserProfile(@Path("id") userId: String): Response<ApiResponse<UserResponse>>

        @PUT("users/{id}")
        suspend fun updateUserProfile(
            @Path("id") userId: String,
            @Body request: UpdateUserRequest
        ): Response<ApiResponse<UserResponse>>

        // Customer orders
        @GET("users/{id}/orders")
        suspend fun getCustomerOrders(@Path("id") userId: String): Response<ApiResponse<List<OrderResponse>>>
    }
