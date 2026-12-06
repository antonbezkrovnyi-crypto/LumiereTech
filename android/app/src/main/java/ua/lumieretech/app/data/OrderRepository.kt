package ua.lumieretech.app.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import retrofit2.HttpException
import ua.lumieretech.app.data.local.CartItemEntity
import ua.lumieretech.app.data.local.LocalOrderDao
import ua.lumieretech.app.data.local.LocalOrderEntity
import ua.lumieretech.app.data.remote.ApiError
import ua.lumieretech.app.data.remote.CreateOrderRequest
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.remote.OrderItemRequest
import ua.lumieretech.app.data.remote.ShopApi
import java.io.IOException
import java.util.UUID
import java.time.Instant

@Serializable
data class StoredItem(
    val productId: Long,
    val name: String,
    val price: Double,
    val quantity: Int,
    val variantId: Long = 0,
    val variantLabel: String = "",
)

private val itemsSerializer = ListSerializer(StoredItem.serializer())

fun LocalOrderEntity.items(): List<StoredItem> =
    runCatching { Network.json.decodeFromString(itemsSerializer, itemsJson) }.getOrDefault(emptyList())

enum class SyncOutcome { DONE, RETRY }

class OrderRepository(
    private val dao: LocalOrderDao,
    private val api: ShopApi,
    private val session: SessionStore,
) {
    fun observe(userId: Long): Flow<List<LocalOrderEntity>> = dao.observeForUser(userId)

    suspend fun placeOrder(
        userId: Long,
        cart: List<CartItemEntity>,
        address: String,
        phone: String,
        note: String?,
    ) {
        val stored = cart.map { StoredItem(it.productId, it.name, it.price, it.quantity, it.variantId, it.variantLabel) }
        val order = LocalOrderEntity(
            clientOrderId = UUID.randomUUID().toString(),
            userId = userId,
            itemsJson = Network.json.encodeToString(itemsSerializer, stored),
            total = cart.sumOf { it.price * it.quantity },
            deliveryAddress = address.trim(),
            phone = phone.trim(),
            note = note?.trim()?.ifEmpty { null },
            createdAt = System.currentTimeMillis(),
            syncState = "PENDING",
            serverId = null,
            serverStatus = null,
            lastError = null,
        )
        dao.placeAndClearCart(order)
    }

    suspend fun syncPending(): SyncOutcome {
        val user = session.user.value ?: return SyncOutcome.DONE

        for (order in dao.pendingForUser(user.id)) {
            val request = CreateOrderRequest(
                clientOrderId = order.clientOrderId,
                items = order.items().map { OrderItemRequest(it.productId, it.quantity, it.variantId.takeIf { id -> id != 0L }) },
                deliveryAddress = order.deliveryAddress,
                phone = order.phone,
                note = order.note,
            )
            try {
                val dto = api.createOrder(request)
                dao.upsert(
                    order.copy(
                        syncState = "SENT",
                        serverId = dto.id,
                        serverStatus = dto.status,
                        total = dto.total,
                        lastError = null,
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                dao.upsert(order.copy(lastError = "Немає зʼєднання з сервером"))
                return SyncOutcome.RETRY
            } catch (e: HttpException) {
                when (e.code()) {
                    401 -> {
                        dao.upsert(order.copy(lastError = "Потрібно увійти знову"))
                        return SyncOutcome.DONE
                    }
                    in 500..599 -> {
                        dao.upsert(order.copy(lastError = "Сервер тимчасово недоступний"))
                        return SyncOutcome.RETRY
                    }
                    else -> dao.upsert(order.copy(syncState = "FAILED", lastError = errorText(e)))
                }
            }
        }
        return SyncOutcome.DONE
    }

    suspend fun refreshFromServer(): Boolean {
        val user = session.user.value ?: return false
        return try {
            for (dto in api.orders()) {
                val stored = dao.get(dto.clientOrderId)
                val base = stored ?: LocalOrderEntity(
                    clientOrderId = dto.clientOrderId,
                    userId = user.id,
                    itemsJson = Network.json.encodeToString(
                        itemsSerializer,
                        dto.items.map {
                            StoredItem(it.productId, it.name, it.unitPrice, it.quantity, it.variantId ?: 0L, it.variantLabel ?: "")
                        },
                    ),
                    total = dto.total,
                    deliveryAddress = dto.deliveryAddress,
                    phone = dto.phone,
                    note = dto.note,
                    createdAt = runCatching { Instant.parse(dto.createdAt).toEpochMilli() }
                        .getOrElse { System.currentTimeMillis() },
                    syncState = "SENT",
                    serverId = null,
                    serverStatus = null,
                    lastError = null,
                )
                dao.upsert(
                    base.copy(
                        syncState = "SENT",
                        serverId = dto.id,
                        serverStatus = dto.status,
                        total = dto.total,
                        lastError = null,
                    )
                )
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    private fun errorText(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val parsed = body?.let {
            runCatching { Network.json.decodeFromString(ApiError.serializer(), it) }.getOrNull()
        }
        return parsed?.message?.takeIf { it.isNotBlank() } ?: "Помилка сервера (${e.code()})"
    }
}