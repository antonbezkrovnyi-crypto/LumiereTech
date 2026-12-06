package ua.lumieretech.app

import android.app.Application
import android.util.Log
import androidx.room.Room
import com.google.firebase.messaging.FirebaseMessaging
import ua.lumieretech.app.data.AuthRepository
import ua.lumieretech.app.data.CartRepository
import ua.lumieretech.app.data.DeviceRegistrar
import ua.lumieretech.app.data.OrderRepository
import ua.lumieretech.app.data.ProductRepository
import ua.lumieretech.app.data.PushTokenStore
import ua.lumieretech.app.data.SessionStore
import ua.lumieretech.app.data.local.AppDatabase
import ua.lumieretech.app.data.local.MIGRATION_3_4
import ua.lumieretech.app.data.remote.Network
import ua.lumieretech.app.data.sync.DeviceScheduler
import ua.lumieretech.app.data.sync.SyncScheduler
import ua.lumieretech.app.push.Notifications
import ua.lumieretech.app.data.SettingsRepository
import ua.lumieretech.app.data.local.MIGRATION_4_5
import ua.lumieretech.app.data.local.MIGRATION_5_6

class LumiereApp : Application() {

    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "lumieretech.db")
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .fallbackToDestructiveMigration(true)
            .build()
    }

    val cartRepository: CartRepository by lazy { CartRepository(database.cartDao()) }

    val productRepository: ProductRepository by lazy { ProductRepository(database.productDao()) }

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(database.settingsDao()) }

    val session: SessionStore by lazy { SessionStore(this) }

    val pushTokenStore: PushTokenStore by lazy { PushTokenStore(this) }

    val deviceRegistrar: DeviceRegistrar by lazy {
        DeviceRegistrar(Network.api, session, pushTokenStore)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(Network.api, session, deviceRegistrar)
    }

    val orderRepository: OrderRepository by lazy {
        OrderRepository(database.orderDao(), Network.api, session)
    }

    override fun onCreate() {
        super.onCreate()
        Network.tokenProvider = { session.token }
        Notifications.createChannels(this)

        SyncScheduler.enqueue(this)

        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("FCM", "token=${task.result}")
                pushTokenStore.token = task.result
                DeviceScheduler.enqueue(this)
            } else {
                Log.w("FCM", "token failed", task.exception)
            }
        }
    }
}