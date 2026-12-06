package ua.lumieretech.app.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(val id: Long, val name: String)

@Serializable
data class ProductDto(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String? = null,
    val stock: Int,
    val specs: Map<String, String> = emptyMap(),
    val variants: List<VariantDto> = emptyList(),
)

@Serializable
data class VariantDto(
    val id: Long,
    val label: String,
    val options: Map<String, String> = emptyMap(),
    val price: Double,
    val stock: Int,
    val specs: Map<String, String> = emptyMap(),
)

@Serializable
data class PageDto<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
    val totalPages: Int,
)
@Serializable
data class UserDto(val id: Long, val email: String, val name: String)

@Serializable
data class AuthResponse(val token: String, val user: UserDto)

@Serializable
data class RegisterRequest(val email: String, val password: String, val name: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class ApiError(
    val status: Int = 0,
    val message: String = "",
    val details: Map<String, String>? = null,
)
@Serializable
data class OrderItemRequest(val productId: Long, val quantity: Int, val variantId: Long? = null)

@Serializable
data class CreateOrderRequest(
    val clientOrderId: String,
    val items: List<OrderItemRequest>,
    val deliveryAddress: String,
    val phone: String,
    val note: String? = null,
)

@Serializable
data class OrderItemDto(
    val productId: Long,
    val name: String,
    val unitPrice: Double,
    val quantity: Int,
    val lineTotal: Double,
    val variantId: Long? = null,
    val variantLabel: String? = null,
)

@Serializable
data class OrderDto(
    val id: Long,
    val clientOrderId: String,
    val status: String,
    val total: Double,
    val deliveryAddress: String,
    val phone: String,
    val note: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val items: List<OrderItemDto> = emptyList(),
)
@Serializable
data class RegisterDeviceRequest(val token: String, val platform: String = "android")