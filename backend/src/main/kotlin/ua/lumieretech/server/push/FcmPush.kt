package ua.lumieretech.server.push

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.AndroidConfig
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingException
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.MessagingErrorCode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import ua.lumieretech.server.domain.OrderStatus
import ua.lumieretech.server.repo.DeviceTokenRepository
import ua.lumieretech.server.service.DeviceService
import java.io.File
import java.io.FileInputStream

class FcmPushService(
    private val devices: DeviceTokenRepository,
    private val deviceService: DeviceService,
    private val messaging: FirebaseMessaging,
) : PushService {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun notifyOrderStatusChanged(userId: Long, orderId: Long, status: OrderStatus) {
        val tokens = devices.findAllByUserId(userId)
        log.info("PUSH(FCM): замовлення #{} -> {} (пристроїв: {})", orderId, status, tokens.size)

        for (device in tokens) {
            val message = Message.builder()
                .setToken(device.token)
                .putData("type", "order_status")
                .putData("orderId", orderId.toString())
                .putData("status", status.name)
                .putData("title", "Замовлення №$orderId")
                .putData("body", statusText(status))
                .setAndroidConfig(
                    AndroidConfig.builder().setPriority(AndroidConfig.Priority.HIGH).build()
                )
                .build()
            try {
                messaging.send(message)
            } catch (e: FirebaseMessagingException) {
                if (e.messagingErrorCode == MessagingErrorCode.UNREGISTERED) {
                    // застосунок видалено або токен застарів: прибираємо його
                    deviceService.unregister(userId, device.token)
                    log.info("Токен більше не діє, видалено: {}…", device.token.take(12))
                } else {
                    log.warn("FCM: не вдалося надіслати на {}…: {}", device.token.take(12), e.message)
                }
            }
        }
    }

    private fun statusText(status: OrderStatus): String = when (status) {
        OrderStatus.NEW -> "Замовлення прийнято"
        OrderStatus.CONFIRMED -> "Замовлення підтверджено"
        OrderStatus.SHIPPED -> "Замовлення відправлено"
        OrderStatus.DELIVERED -> "Замовлення доставлено"
        OrderStatus.CANCELLED -> "Замовлення скасовано"
    }
}

@Configuration
class PushConfig(
    @Value("\${lumiere.push.fcm-credentials:firebase-service-account.json}")
    private val credentialsPath: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    @Primary
    fun pushService(
        devices: DeviceTokenRepository,
        deviceService: DeviceService,
        logging: LoggingPushService,
    ): PushService {
        val file = File(credentialsPath)
        if (!file.exists()) {
            log.warn("Файл ключа Firebase не знайдено ({}): push лише пишуться в лог", file.absolutePath)
            return logging
        }
        if (FirebaseApp.getApps().isEmpty()) {
            FileInputStream(file).use { stream ->
                val options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(stream))
                    .build()
                FirebaseApp.initializeApp(options)
            }
        }
        log.info("Push Service: Firebase Cloud Messaging підключено")
        return FcmPushService(devices, deviceService, FirebaseMessaging.getInstance())
    }
}