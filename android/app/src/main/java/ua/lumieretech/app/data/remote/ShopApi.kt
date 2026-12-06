package ua.lumieretech.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.DELETE

interface ShopApi {

    @GET("api/categories")
    suspend fun categories(): List<CategoryDto>

    @GET("api/products")
    suspend fun products(
        @Query("q") query: String? = null,
        @Query("categoryId") categoryId: Long? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): PageDto<ProductDto>

    @GET("api/products/{id}")
    suspend fun product(@Path("id") id: Long): ProductDto

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("api/auth/me")
    suspend fun me(): UserDto

    @POST("api/orders")
    suspend fun createOrder(@Body body: CreateOrderRequest): OrderDto

    @GET("api/orders")
    suspend fun orders(): List<OrderDto>

    @POST("api/devices")
    suspend fun registerDevice(@Body body: RegisterDeviceRequest)

    @DELETE("api/devices")
    suspend fun unregisterDevice(@Query("token") token: String)
}