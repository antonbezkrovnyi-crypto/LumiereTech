package ua.lumieretech.app.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.data.sync.DeviceScheduler
import ua.lumieretech.app.data.sync.SyncScheduler
import kotlinx.coroutines.runBlocking

class LumiereMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        val app = applicationContext as LumiereApp
        app.pushTokenStore.token = token
        DeviceScheduler.enqueue(app)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val app = applicationContext as LumiereApp
        val data = message.data
        val title = data["title"] ?: message.notification?.title ?: "LumièreTech"
        val body = data["body"] ?: message.notification?.body ?: return

        val enabled = runBlocking { app.settingsRepository.current().notificationsEnabled }
        if (enabled) {
            Notifications.showOrderUpdate(this, title, body, data["orderId"]?.toLongOrNull())
        }
        SyncScheduler.enqueue(applicationContext)
    }
}