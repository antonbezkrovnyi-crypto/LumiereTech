package ua.lumieretech.app.data

import kotlinx.coroutines.flow.Flow
import ua.lumieretech.app.data.local.CartDao
import ua.lumieretech.app.data.local.CartItemEntity
import ua.lumieretech.app.data.remote.ProductDto
import ua.lumieretech.app.data.remote.VariantDto

class CartRepository(private val dao: CartDao) {

    val items: Flow<List<CartItemEntity>> = dao.observeAll()

    /** Додає одну одиницю товару (з вибраним варіантом, якщо він є). false — досягнуто залишку на складі. */
    suspend fun add(product: ProductDto, variant: VariantDto? = null): Boolean {
        val variantId = variant?.id ?: 0L
        val stock = variant?.stock ?: product.stock
        val existing = dao.get(product.id, variantId)
        val current = existing?.quantity ?: 0
        if (current >= stock) return false
        dao.upsert(
            CartItemEntity(
                productId = product.id,
                variantId = variantId,
                variantLabel = variant?.label ?: "",
                name = product.name,
                price = variant?.price ?: product.price,
                imageUrl = product.imageUrl,
                quantity = current + 1,
                stock = stock,
            )
        )
        return true
    }

    suspend fun setQuantity(productId: Long, variantId: Long, quantity: Int) {
        val existing = dao.get(productId, variantId) ?: return
        when {
            quantity <= 0 -> dao.delete(productId, variantId)
            else -> dao.upsert(existing.copy(quantity = minOf(quantity, existing.stock)))
        }
    }

    suspend fun remove(productId: Long, variantId: Long) = dao.delete(productId, variantId)

    suspend fun clear() = dao.clear()
}