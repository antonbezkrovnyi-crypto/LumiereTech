package ua.lumieretech.app.data

import ua.lumieretech.app.data.local.CachedProductDao
import ua.lumieretech.app.data.local.CachedProductEntity
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.remote.ProductDto

class ProductRepository(private val dao: CachedProductDao) {

    suspend fun cache(product: ProductDto) = cacheAll(listOf(product))

    suspend fun cacheAll(products: List<ProductDto>) {
        val now = System.currentTimeMillis()
        dao.upsertAll(
            products.map {
                CachedProductEntity(
                    id = it.id,
                    json = Network.json.encodeToString(ProductDto.serializer(), it),
                    cachedAt = now,
                )
            }
        )
    }

    suspend fun cached(id: Long): ProductDto? =
        dao.get(id)?.let { decode(it) }

    suspend fun cachedAll(): List<ProductDto> =
        dao.all().mapNotNull { decode(it) }

    private fun decode(e: CachedProductEntity): ProductDto? =
        runCatching { Network.json.decodeFromString(ProductDto.serializer(), e.json) }.getOrNull()
}