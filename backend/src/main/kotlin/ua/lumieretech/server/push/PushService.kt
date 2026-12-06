package ua.lumieretech.server.push

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import ua.lumieretech.server.domain.OrderStatus
import ua.lumieretech.server.repo.DeviceTokenRepository

data class OrderStatusChanged(val userId: Long, val orderId: Long, val status: OrderStatus)

interface PushService {
    fun notifyOrderStatusChanged(userId: Long, orderId: Long, status: OrderStatus)
}

@Service
class LoggingPushService(private val devices: DeviceTokenRepository) : PushService {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun notifyOrderStatusChanged(userId: Long, orderId: Long, status: OrderStatus) {
        val tokens = devices.findAllByUserId(userId)
        log.info("PUSH: order #{} -> {} (devices: {})", orderId, status, tokens.size)
    }
}

@Component
class OrderStatusPushListener(private val push: PushService) {
    private val log = LoggerFactory.getLogger(javaClass)

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onStatusChanged(event: OrderStatusChanged) {
        try {
            push.notifyOrderStatusChanged(event.userId, event.orderId, event.status)
        } catch (e: Exception) {
            log.warn("Push failed for order #{}", event.orderId, e)
        }
    }
}