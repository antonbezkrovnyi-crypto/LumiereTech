package ua.lumieretech.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(primaryKeys = ["productId", "variantId"])
data class CartItemEntity(
    val productId: Long,
    val variantId: Long = 0,
    val variantLabel: String = "",
    val name: String,
    val price: Double,
    val imageUrl: String?,
    val quantity: Int,
    val stock: Int,
)

@Dao
interface CartDao {
    @Query("SELECT * FROM CartItemEntity ORDER BY name, variantLabel")
    fun observeAll(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM CartItemEntity WHERE productId = :productId AND variantId = :variantId")
    suspend fun get(productId: Long, variantId: Long): CartItemEntity?

    @Upsert
    suspend fun upsert(item: CartItemEntity)

    @Query("DELETE FROM CartItemEntity WHERE productId = :productId AND variantId = :variantId")
    suspend fun delete(productId: Long, variantId: Long)

    @Query("DELETE FROM CartItemEntity")
    suspend fun clear()
}

@Entity
data class LocalOrderEntity(
    @PrimaryKey val clientOrderId: String,
    val userId: Long,
    val itemsJson: String,
    val total: Double,
    val deliveryAddress: String,
    val phone: String,
    val note: String?,
    val createdAt: Long,
    val syncState: String,
    val serverId: Long?,
    val serverStatus: String?,
    val lastError: String?,
)

@Dao
abstract class LocalOrderDao {

    @Query("SELECT * FROM LocalOrderEntity WHERE userId = :userId ORDER BY createdAt DESC")
    abstract fun observeForUser(userId: Long): Flow<List<LocalOrderEntity>>

    @Query("SELECT * FROM LocalOrderEntity WHERE userId = :userId AND syncState = 'PENDING' ORDER BY createdAt")
    abstract suspend fun pendingForUser(userId: Long): List<LocalOrderEntity>

    @Query("SELECT * FROM LocalOrderEntity WHERE clientOrderId = :id")
    abstract suspend fun get(id: String): LocalOrderEntity?

    @Upsert
    abstract suspend fun upsert(order: LocalOrderEntity)

    @Query("DELETE FROM CartItemEntity")
    abstract suspend fun clearCart()

    @Transaction
    open suspend fun placeAndClearCart(order: LocalOrderEntity) {
        upsert(order)
        clearCart()
    }
}

@Entity
data class CachedProductEntity(
    @PrimaryKey val id: Long,
    val json: String,
    val cachedAt: Long,
)

@Dao
interface CachedProductDao {
    @Query("SELECT * FROM CachedProductEntity WHERE id = :id")
    suspend fun get(id: Long): CachedProductEntity?

    @Query("SELECT * FROM CachedProductEntity ORDER BY cachedAt DESC")
    suspend fun all(): List<CachedProductEntity>

    @Upsert
    suspend fun upsertAll(items: List<CachedProductEntity>)
}

@Entity
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String,
    val notificationsEnabled: Boolean,
)

@Dao
interface SettingsDao {
    @Query("SELECT * FROM SettingsEntity WHERE id = 1")
    fun observe(): Flow<SettingsEntity?>

    @Query("SELECT * FROM SettingsEntity WHERE id = 1")
    suspend fun get(): SettingsEntity?

    @Upsert
    suspend fun upsert(settings: SettingsEntity)
}

@Database(
    entities = [
        CartItemEntity::class,
        LocalOrderEntity::class,
        CachedProductEntity::class,
        SettingsEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): LocalOrderDao
    abstract fun productDao(): CachedProductDao
    abstract fun settingsDao(): SettingsDao
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `CachedProductEntity` " +
                    "(`id` INTEGER NOT NULL, `json` TEXT NOT NULL, `cachedAt` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`id`))"
        )
    }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `SettingsEntity` " +
                    "(`id` INTEGER NOT NULL, `themeMode` TEXT NOT NULL, " +
                    "`notificationsEnabled` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
    }
}
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `CartItemEntity`")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `CartItemEntity` " +
                    "(`productId` INTEGER NOT NULL, `variantId` INTEGER NOT NULL, " +
                    "`variantLabel` TEXT NOT NULL, `name` TEXT NOT NULL, `price` REAL NOT NULL, " +
                    "`imageUrl` TEXT, `quantity` INTEGER NOT NULL, `stock` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`productId`, `variantId`))"
        )
    }
}