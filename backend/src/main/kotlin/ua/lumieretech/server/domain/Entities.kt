package ua.lumieretech.server.domain

import jakarta.persistence.*
import org.hibernate.annotations.BatchSize
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "categories")
class Category(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true, length = 100)
    var name: String = "",
)

@Entity
@Table(name = "products")
class Product(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    var category: Category,
    @Column(nullable = false, length = 200)
    var name: String,
    @Column(nullable = false, length = 2000)
    var description: String,
    @Column(nullable = false, precision = 12, scale = 2)
    var price: BigDecimal,
    @Column(name = "image_url", length = 500)
    var imageUrl: String? = null,
    @Column(nullable = false)
    var stock: Int = 0,
    @Column(name = "specs_json", nullable = false, length = 2000)
    var specsJson: String = "{}",
    @OneToMany(mappedBy = "product")
    @OrderBy("sortOrder ASC, id ASC")
    @BatchSize(size = 50)
    var variants: MutableList<ProductVariant> = mutableListOf(),
)

@Entity
@Table(name = "product_variants")
class ProductVariant(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    var product: Product,
    @Column(nullable = false, length = 200)
    var label: String,
    @Column(name = "options_json", nullable = false, length = 1000)
    var optionsJson: String = "{}",
    @Column(nullable = false, precision = 12, scale = 2)
    var price: BigDecimal,
    @Column(nullable = false)
    var stock: Int = 0,
    @Column(name = "sort_order", nullable = false)
    var sortOrder: Int = 0,
    @Column(name = "specs_json", nullable = false, length = 2000)
    var specsJson: String = "{}",
)

@Entity
@Table(name = "users")
class AppUser(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var email: String,
    @Column(name = "password_hash", nullable = false, length = 100)
    var passwordHash: String,
    @Column(nullable = false, length = 100)
    var name: String,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)

@Entity
@Table(name = "auth_tokens")
class AuthToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    var tokenHash: String,
    @Column(name = "user_id", nullable = false)
    var userId: Long,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)

enum class OrderStatus { NEW, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

@Entity
@Table(name = "orders")
class PurchaseOrder(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "user_id", nullable = false)
    var userId: Long,
    @Column(name = "client_order_id", nullable = false, length = 64)
    var clientOrderId: String,
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: OrderStatus = OrderStatus.NEW,
    @Column(nullable = false, precision = 12, scale = 2)
    var total: BigDecimal = BigDecimal.ZERO,
    @Column(name = "delivery_address", nullable = false, length = 500)
    var deliveryAddress: String,
    @Column(nullable = false, length = 32)
    var phone: String,
    @Column(length = 1000)
    var note: String? = null,
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], orphanRemoval = true)
    var items: MutableList<OrderItem> = mutableListOf(),
)

@Entity
@Table(name = "order_items")
class OrderItem(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    var order: PurchaseOrder,
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    var product: Product,
    @Column(name = "product_name", nullable = false, length = 200)
    var productName: String,
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    var unitPrice: BigDecimal,
    @Column(nullable = false)
    var quantity: Int,
    @ManyToOne
    @JoinColumn(name = "variant_id")
    var variant: ProductVariant? = null,
    @Column(name = "variant_label", length = 200)
    var variantLabel: String? = null,
)

@Entity
@Table(name = "device_tokens")
class DeviceToken(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "user_id", nullable = false)
    var userId: Long,
    @Column(nullable = false, unique = true, length = 512)
    var token: String,
    @Column(nullable = false, length = 20)
    var platform: String = "android",
    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),
)