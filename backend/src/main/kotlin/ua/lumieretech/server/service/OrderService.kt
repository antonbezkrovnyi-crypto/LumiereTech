package ua.lumieretech.server.service

import org.springframework.context.ApplicationEventPublisher
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ua.lumieretech.server.domain.OrderItem
import ua.lumieretech.server.domain.OrderStatus
import ua.lumieretech.server.domain.ProductVariant
import ua.lumieretech.server.domain.PurchaseOrder
import ua.lumieretech.server.dto.CreateOrderRequest
import ua.lumieretech.server.dto.OrderDto
import ua.lumieretech.server.dto.toDto
import ua.lumieretech.server.push.OrderStatusChanged
import ua.lumieretech.server.repo.ProductRepository
import ua.lumieretech.server.repo.ProductVariantRepository
import ua.lumieretech.server.repo.PurchaseOrderRepository
import ua.lumieretech.server.web.ApiException
import java.math.BigDecimal
import java.time.Instant

data class CreateOrderResult(val order: OrderDto, val created: Boolean)

private data class LineKey(val productId: Long, val variantId: Long?)

@Service
class OrderService(
    private val orders: PurchaseOrderRepository,
    private val products: ProductRepository,
    private val variants: ProductVariantRepository,
    private val events: ApplicationEventPublisher,
) {
    @Transactional
    fun create(userId: Long, req: CreateOrderRequest): CreateOrderResult {
        val clientOrderId = req.clientOrderId.trim()

        orders.findByUserIdAndClientOrderId(userId, clientOrderId)?.let {
            return CreateOrderResult(it.toDto(), created = false)
        }

        // Кількості за парою «товар + варіант»: однакові позиції об'єднуються.
        val wanted: Map<LineKey, Int> = req.items
            .groupingBy { LineKey(it.productId, it.variantId) }
            .fold(0) { acc, item -> acc + item.quantity }

        // Спершу блокуємо товари, потім варіанти, завжди за зростанням id (без взаємних блокувань).
        val productIds = wanted.keys.map { it.productId }.toSet()
        val lockedProducts = products.lockAllByIdIn(productIds.sorted()).associateBy { it.id!! }
        val missing = productIds - lockedProducts.keys
        if (missing.isNotEmpty()) {
            throw ApiException(HttpStatus.NOT_FOUND, "Товар не знайдено: " + missing.sorted().joinToString())
        }

        val variantIds = wanted.keys.mapNotNull { it.variantId }.toSet()
        val lockedVariants: Map<Long, ProductVariant> =
            if (variantIds.isEmpty()) emptyMap()
            else variants.lockAllByIdIn(variantIds.sorted()).associateBy { it.id!! }

        val now = Instant.now()
        val order = PurchaseOrder(
            userId = userId,
            clientOrderId = clientOrderId,
            status = OrderStatus.NEW,
            deliveryAddress = req.deliveryAddress.trim(),
            phone = req.phone.trim(),
            note = req.note?.trim()?.ifBlank { null },
            createdAt = now,
            updatedAt = now,
        )

        var total = BigDecimal.ZERO
        for ((key, quantity) in wanted) {
            val product = lockedProducts.getValue(key.productId)

            val variant: ProductVariant? = key.variantId?.let { id ->
                lockedVariants[id]?.takeIf { it.product.id == product.id }
                    ?: throw ApiException(HttpStatus.NOT_FOUND, "Варіант товару «${product.name}» не знайдено")
            }
            if (variant == null && product.variants.isNotEmpty()) {
                throw ApiException(HttpStatus.BAD_REQUEST, "Оберіть варіант товару «${product.name}»")
            }

            val available = variant?.stock ?: product.stock
            val unitPrice = variant?.price ?: product.price
            if (available < quantity) {
                val title = if (variant != null) "${product.name} (${variant.label})" else product.name
                throw ApiException(
                    HttpStatus.CONFLICT,
                    "Недостатньо товару «$title» на складі (доступно: $available)",
                )
            }

            variant?.let { it.stock -= quantity }
            product.stock -= quantity // загальний залишок товару = сума залишків його варіантів
            total = total.add(unitPrice.multiply(BigDecimal(quantity)))
            order.items.add(
                OrderItem(
                    order = order,
                    product = product,
                    productName = product.name,
                    unitPrice = unitPrice,
                    quantity = quantity,
                    variant = variant,
                    variantLabel = variant?.label,
                ),
            )
        }
        order.total = total
        return CreateOrderResult(orders.save(order).toDto(), created = true)
    }

    @Transactional
    fun updateStatus(orderId: Long, newStatus: OrderStatus): OrderDto {
        val order = orders.findById(orderId)
            .orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Замовлення не знайдено") }
        if (order.status == newStatus) return order.toDto()
        if (order.status == OrderStatus.DELIVERED || order.status == OrderStatus.CANCELLED) {
            throw ApiException(HttpStatus.CONFLICT, "Статус завершеного замовлення змінити не можна")
        }
        if (newStatus == OrderStatus.CANCELLED) {
            // Скасування повертає товари на склад: і загальний залишок, і залишок варіанта.
            val lockedProducts = products.lockAllByIdIn(order.items.map { it.product.id!! }.sorted())
                .associateBy { it.id!! }
            val variantIds = order.items.mapNotNull { it.variant?.id }.sorted()
            val lockedVariants: Map<Long, ProductVariant> =
                if (variantIds.isEmpty()) emptyMap()
                else variants.lockAllByIdIn(variantIds).associateBy { it.id!! }

            order.items.forEach { item ->
                lockedProducts[item.product.id!!]?.let { it.stock += item.quantity }
                item.variant?.id?.let { id -> lockedVariants[id]?.let { it.stock += item.quantity } }
            }
        }
        order.status = newStatus
        order.updatedAt = Instant.now()
        events.publishEvent(OrderStatusChanged(order.userId, order.id!!, newStatus))
        return order.toDto()
    }

    @Transactional(readOnly = true)
    fun history(userId: Long): List<OrderDto> =
        orders.findAllByUserIdOrderByCreatedAtDesc(userId).map { it.toDto() }

    @Transactional(readOnly = true)
    fun get(userId: Long, orderId: Long): OrderDto =
        (orders.findByIdAndUserId(orderId, userId)
            ?: throw ApiException(HttpStatus.NOT_FOUND, "Замовлення не знайдено")).toDto()
}