package ua.lumieretech.server.repo

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import ua.lumieretech.server.domain.Category
import ua.lumieretech.server.domain.Product
import ua.lumieretech.server.domain.ProductVariant
import ua.lumieretech.server.domain.AppUser
import ua.lumieretech.server.domain.AuthToken
import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import ua.lumieretech.server.domain.PurchaseOrder
import ua.lumieretech.server.domain.DeviceToken

interface CategoryRepository : JpaRepository<Category, Long>

interface ProductRepository : JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    fun lockAllByIdIn(@Param("ids") ids: Collection<Long>): List<Product>
}

interface ProductVariantRepository : JpaRepository<ProductVariant, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ProductVariant v where v.id in :ids order by v.id")
    fun lockAllByIdIn(@Param("ids") ids: Collection<Long>): List<ProductVariant>
}

interface AppUserRepository : JpaRepository<AppUser, Long> {
    fun findByEmail(email: String): AppUser?
}

interface AuthTokenRepository : JpaRepository<AuthToken, Long> {
    fun findByTokenHash(tokenHash: String): AuthToken?
}

interface PurchaseOrderRepository : JpaRepository<PurchaseOrder, Long> {
    fun findAllByUserIdOrderByCreatedAtDesc(userId: Long): List<PurchaseOrder>
    fun findByIdAndUserId(id: Long, userId: Long): PurchaseOrder?
    fun findByUserIdAndClientOrderId(userId: Long, clientOrderId: String): PurchaseOrder?
}

interface DeviceTokenRepository : JpaRepository<DeviceToken, Long> {
    fun findByToken(token: String): DeviceToken?
    fun findAllByUserId(userId: Long): List<DeviceToken>
    fun deleteByTokenAndUserId(token: String, userId: Long): Long
}