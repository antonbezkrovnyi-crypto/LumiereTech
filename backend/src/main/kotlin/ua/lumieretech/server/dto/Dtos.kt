package ua.lumieretech.server.dto

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import ua.lumieretech.server.domain.Category
import ua.lumieretech.server.domain.Product
import ua.lumieretech.server.domain.ProductVariant
import java.math.BigDecimal
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import ua.lumieretech.server.domain.AppUser
import jakarta.validation.Valid
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import ua.lumieretech.server.domain.OrderStatus
import ua.lumieretech.server.domain.PurchaseOrder
import java.time.Instant

data class ProductDto(
    val id: Long,
    val categoryId: Long,
    val categoryName: String,
    val name: String,
    val description: String,
    val price: BigDecimal,
    val imageUrl: String?,
    val stock: Int,
    val specs: Map<String, String>,
    val variants: List<VariantDto> = emptyList(),
)

data class VariantDto(
    val id: Long,
    val label: String,
    val options: Map<String, String>,
    val price: BigDecimal,
    val stock: Int,
    val specs: Map<String, String> = emptyMap(),
)

fun ProductVariant.toDto(mapper: ObjectMapper) = VariantDto(
    id = id!!,
    label = label,
    options = runCatching { mapper.readValue<LinkedHashMap<String, String>>(optionsJson) }
        .getOrDefault(linkedMapOf()),
    price = price,
    stock = stock,
    specs = runCatching { mapper.readValue<LinkedHashMap<String, String>>(specsJson) }
        .getOrDefault(linkedMapOf()),
)

fun Product.toDto(mapper: ObjectMapper) = ProductDto(
    id = id!!,
    categoryId = category.id!!,
    categoryName = category.name,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    stock = stock,
    specs = runCatching { mapper.readValue<LinkedHashMap<String, String>>(specsJson) }
        .getOrDefault(linkedMapOf()),
    variants = variants.map { it.toDto(mapper) },
)

data class CategoryDto(val id: Long, val name: String)

fun Category.toDto() = CategoryDto(id!!, name)

data class PageDto<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalItems: Long,
    val totalPages: Int,
)

data class RegisterRequest(
    @field:NotBlank @field:Email @field:Size(max = 255) val email: String,
    @field:NotBlank @field:Size(min = 6, max = 72) val password: String,
    @field:NotBlank @field:Size(max = 100) val name: String,
)

data class LoginRequest(
    @field:NotBlank val email: String,
    @field:NotBlank val password: String,
)

data class UserDto(val id: Long, val email: String, val name: String)

data class AuthResponse(val token: String, val user: UserDto)

fun AppUser.toDto() = UserDto(id!!, email, name)

data class OrderItemRequest(
    val productId: Long,
    @field:Min(1) @field:Max(99) val quantity: Int,
    val variantId: Long? = null,
)

data class CreateOrderRequest(
    @field:NotBlank @field:Size(max = 64) val clientOrderId: String,
    @field:NotEmpty @field:Size(max = 50) @field:Valid val items: List<OrderItemRequest>,
    @field:NotBlank @field:Size(max = 500) val deliveryAddress: String,
    @field:NotBlank @field:Size(max = 32) val phone: String,
    @field:Size(max = 1000) val note: String? = null,
)

data class OrderItemDto(
    val productId: Long,
    val name: String,
    val unitPrice: BigDecimal,
    val quantity: Int,
    val lineTotal: BigDecimal,
    val variantId: Long? = null,
    val variantLabel: String? = null,
)

data class OrderDto(
    val id: Long,
    val clientOrderId: String,
    val status: OrderStatus,
    val total: BigDecimal,
    val deliveryAddress: String,
    val phone: String,
    val note: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val items: List<OrderItemDto>,
)

fun PurchaseOrder.toDto() = OrderDto(
    id = id!!,
    clientOrderId = clientOrderId,
    status = status,
    total = total,
    deliveryAddress = deliveryAddress,
    phone = phone,
    note = note,
    createdAt = createdAt,
    updatedAt = updatedAt,
    items = items.map {
        OrderItemDto(
            productId = it.product.id!!,
            name = it.productName,
            unitPrice = it.unitPrice,
            quantity = it.quantity,
            lineTotal = it.unitPrice.multiply(BigDecimal(it.quantity)),
            variantId = it.variant?.id,
            variantLabel = it.variantLabel,
        )
    },
)

data class RegisterDeviceRequest(
    @field:NotBlank @field:Size(max = 512) val token: String,
    @field:Size(max = 20) val platform: String = "android",
)

data class UpdateStatusRequest(val status: OrderStatus)